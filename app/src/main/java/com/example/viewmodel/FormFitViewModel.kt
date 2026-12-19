package com.example.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FormFitRepository
import com.example.data.FullExerciseCatalog
import com.example.data.TrainingPlansData
import com.example.data.YogaData
import com.example.data.cloud.CloudSyncRepository
import com.example.data.local.FormFitDatabase
import com.example.data.local.PreferencesRepository
import com.example.model.ActiveWorkoutState
import com.example.model.ActiveYogaState
import com.example.model.CustomRoutine
import com.example.model.Equipment
import com.example.model.Exercise
import com.example.model.ExerciseCategory
import com.example.model.JointId
import com.example.model.MuscleId
import com.example.model.PersonalRecord
import com.example.model.PlanDay
import com.example.model.TrainingPlan
import com.example.model.UserSettings
import com.example.model.WeightPoint
import com.example.model.WorkoutProgressState
import com.example.model.YogaFlow
import com.example.model.YogaPose
import com.example.services.AudioService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface CloudSyncStatus {
    data object Idle : CloudSyncStatus
    data object Syncing : CloudSyncStatus
    data class Synced(val message: String) : CloudSyncStatus
    data class Error(val message: String) : CloudSyncStatus
}

class FormFitViewModel @JvmOverloads constructor(
    application: Application,
    private val cloudSyncRepository: CloudSyncRepository = CloudSyncRepository(application)
) : AndroidViewModel(application) {
    private val database = FormFitDatabase.getInstance(application)
    private val preferencesRepository = PreferencesRepository(application)
    private val repository = FormFitRepository(database.formFitDao(), preferencesRepository)
    private val audioService = AudioService(application)

    private val _syncStatus = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Idle)
    val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

    private var profileObserverJob: Job? = null

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings()
    )

    val progress: StateFlow<WorkoutProgressState> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutProgressState()
    )

    val weightHistory: StateFlow<List<WeightPoint>> = repository.weightHistoryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val weeklyMuscleLoad: StateFlow<Map<MuscleId, Float>> = repository.weeklyMuscleLoadFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val customRoutines: StateFlow<List<CustomRoutine>> = repository.customRoutinesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val personalRecords: StateFlow<Map<String, PersonalRecord>> = repository.personalRecordsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val isSpeaking: StateFlow<Boolean> = audioService.isSpeaking

    private val _selectedCategory = MutableStateFlow(ExerciseCategory.ALL)
    val selectedCategory: StateFlow<ExerciseCategory> = _selectedCategory.asStateFlow()

    private val _selectedEquipment = MutableStateFlow(Equipment.ALL)
    val selectedEquipment: StateFlow<Equipment> = _selectedEquipment.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlyBookmarked = MutableStateFlow(false)
    val onlyBookmarked: StateFlow<Boolean> = _onlyBookmarked.asStateFlow()

    private val _workoutState = MutableStateFlow(ActiveWorkoutState())
    val workoutState: StateFlow<ActiveWorkoutState> = _workoutState.asStateFlow()

    private val _yogaState = MutableStateFlow(ActiveYogaState())
    val yogaState: StateFlow<ActiveYogaState> = _yogaState.asStateFlow()

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private var restTimerJob: Job? = null
    private var elapsedJob: Job? = null
    private var yogaTimerJob: Job? = null

    val allExercises: List<Exercise> = FullExerciseCatalog.extendedExercises
    val allPlans: List<TrainingPlan> = TrainingPlansData.plans
    val allYogaPoses: List<YogaPose> = YogaData.poses
    val allYogaFlows: List<YogaFlow> = YogaData.flows

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isInitialized.value = true
        }
        viewModelScope.launch {
            settings.collect { s ->
                audioService.soundEnabled = s.soundEnabled
                audioService.voiceEnabled = s.voiceEnabled
                if (!s.voiceEnabled) audioService.stopCoach()
            }
        }
        startCloudProfileListener()
    }

    private fun startCloudProfileListener() {
        profileObserverJob?.cancel()
        profileObserverJob = viewModelScope.launch {
            cloudSyncRepository.observeProfile()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _syncStatus.value = CloudSyncStatus.Error(
                        firestoreError?.localizedMessage ?: error.localizedMessage ?: "Cloud sync paused"
                    )
                }
                .collect { profile ->
                    if (profile != null) {
                        _syncStatus.value = CloudSyncStatus.Synced("Cloud synced")
                    }
                }
        }
    }

    fun cancelCloudListeners() {
        profileObserverJob?.cancel()
        profileObserverJob = null
    }

    fun syncNow() {
        viewModelScope.launch {
            _syncStatus.value = CloudSyncStatus.Syncing
            val result = cloudSyncRepository.pushSnapshotToCloud(
                settings = settings.value,
                personalRecords = personalRecords.value,
                customRoutines = customRoutines.value,
                latestWeight = weightHistory.value.lastOrNull()
            )
            _syncStatus.value = result.fold(
                onSuccess = { CloudSyncStatus.Synced("All data backed up to cloud") },
                onFailure = { CloudSyncStatus.Error(it.localizedMessage ?: "Sync failed. Check connection.") }
            )
        }
    }

    fun selectCategory(category: ExerciseCategory) { _selectedCategory.value = category }
    fun selectEquipment(equipment: Equipment) { _selectedEquipment.value = equipment }
    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun toggleOnlyBookmarked() { _onlyBookmarked.value = !_onlyBookmarked.value }

    fun completeOnboarding(heightCm: Float, weightKg: Float) {
        viewModelScope.launch { repository.completeOnboarding(heightCm, weightKg) }
    }

    fun toggleDarkMode(enabled: Boolean) { viewModelScope.launch { repository.setDarkMode(enabled) } }
    fun toggleSound(enabled: Boolean) { viewModelScope.launch { repository.setSoundEnabled(enabled) } }
    fun toggleVoice(enabled: Boolean) { viewModelScope.launch { repository.setVoiceEnabled(enabled) } }
    fun setUseKg(useKg: Boolean) { viewModelScope.launch { repository.setUseKg(useKg) } }
    fun updateHeightCm(cm: Float) { viewModelScope.launch { repository.setHeightCm(cm) } }
    fun updateShoulderWidth(cm: Float) { viewModelScope.launch { repository.setShoulderWidthCm(cm) } }
    fun updateHipWidth(cm: Float) { viewModelScope.launch { repository.setHipWidthCm(cm) } }
    fun toggleSensitiveJoint(joint: JointId) { viewModelScope.launch { repository.toggleSensitiveJoint(joint) } }
    fun selectPlan(planId: String) { viewModelScope.launch { repository.setActivePlanId(planId) } }
    fun toggleBookmark(exerciseId: String) { viewModelScope.launch { repository.toggleBookmark(exerciseId) } }
    fun setCustomVideoUri(exerciseId: String, uri: String?) {
        viewModelScope.launch { repository.setCustomVideoUri(exerciseId, uri) }
    }

    fun saveCustomRoutine(name: String, exerciseIds: List<String>) {
        viewModelScope.launch {
            repository.saveCustomRoutine(name, exerciseIds)
            cloudSyncRepository.syncCustomRoutine(System.currentTimeMillis(), name, exerciseIds)
        }
    }

    fun deleteCustomRoutine(id: Long) {
        viewModelScope.launch { repository.deleteCustomRoutine(id) }
    }

    fun savePersonalRecord(exerciseId: String, weightKg: Float, reps: Int) {
        viewModelScope.launch {
            repository.savePersonalRecord(exerciseId, weightKg, reps)
            cloudSyncRepository.upsertPersonalRecord(exerciseId, weightKg, reps)
        }
    }

    fun logWeight(weightKg: Float) {
        viewModelScope.launch {
            repository.logWeight(weightKg)
            val label = java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(java.util.Date())
            cloudSyncRepository.syncWeightEntry(weightKg, label)
        }
    }
    fun updateWeightEntry(id: Long, weightKg: Float) { viewModelScope.launch { repository.updateWeight(id, weightKg) } }

    fun resetAllData(deleteCloud: Boolean) {
        viewModelScope.launch {
            audioService.stopCoach()
            cancelTimers()
            if (deleteCloud) {
                val cloudResult = cloudSyncRepository.deleteAllUserData()
                if (cloudResult.isFailure) {
                    Toast.makeText(
                        getApplication(),
                        "Cloud delete failed — local cleared. Retry from Settings.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
            preferencesRepository.clearAll()
            _workoutState.value = ActiveWorkoutState()
            _yogaState.value = ActiveYogaState()
            _syncStatus.value = CloudSyncStatus.Idle
        }
    }

    fun playCoach(exercise: Exercise) = audioService.playCoach(exercise.coachScript)
    fun playCoachScript(script: String) = audioService.playCoach(script)
    fun stopCoach() = audioService.stopCoach()

    fun startRoutineWorkout() {
        val plan = TrainingPlansData.findById(settings.value.activePlanId)
        val firstStrengthDay = plan.days.firstOrNull { !it.isYogaDay } ?: plan.days.first()
        startPlanDayWorkout(firstStrengthDay)
    }

    fun startPlanDayWorkout(day: PlanDay) {
        val list = day.exerciseIds.mapNotNull { FullExerciseCatalog.findById(it) }
        if (list.isEmpty()) return
        startWorkoutWith(day.title, list)
    }

    fun startCustomRoutine(routine: CustomRoutine) {
        val list = routine.exerciseIds.mapNotNull { FullExerciseCatalog.findById(it) }
        if (list.isEmpty()) return
        startWorkoutWith(routine.name, list)
    }

    fun startSingleExerciseWorkout(exerciseId: String) {
        val exercise = FullExerciseCatalog.findById(exerciseId) ?: return
        startWorkoutWith(exercise.name, listOf(exercise))
    }

    private fun startWorkoutWith(routineName: String, exercises: List<Exercise>) {
        cancelTimers()
        audioService.stopCoach()
        _workoutState.value = ActiveWorkoutState(
            isActive = true,
            routineName = routineName,
            exercises = exercises,
            currentExerciseIndex = 0,
            currentSet = 1,
            isResting = false,
            restRemainingSeconds = 0,
            restTotalSeconds = 0,
            completedSetsTotal = 0,
            isFinished = false,
            elapsedSeconds = 0
        )
        startElapsedTicker()
    }

    private fun startElapsedTicker() {
        elapsedJob?.cancel()
        elapsedJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _workoutState.update { state ->
                    if (state.isActive && !state.isFinished) state.copy(elapsedSeconds = state.elapsedSeconds + 1)
                    else state
                }
            }
        }
    }

    fun completeSet() {
        val current = _workoutState.value
        val exercise = current.currentExercise ?: return
        if (current.isFinished || current.isResting) return

        audioService.playSetComplete()

        val nextCompletedTotal = current.completedSetsTotal + 1
        val isLastSetOfExercise = current.currentSet >= exercise.sets
        val isLastExercise = current.currentExerciseIndex >= current.exercises.lastIndex

        if (isLastSetOfExercise && isLastExercise) {
            cancelTimers()
            audioService.playWorkoutComplete()
            _workoutState.update {
                it.copy(completedSetsTotal = nextCompletedTotal, isResting = false, isFinished = true)
            }
            viewModelScope.launch {
                val dur = current.elapsedSeconds.coerceAtLeast(60)
                repository.logCompletedWorkout(
                    routineName = current.routineName,
                    durationSeconds = dur,
                    setsCompleted = nextCompletedTotal
                )
                cloudSyncRepository.logWorkout(current.routineName, dur, nextCompletedTotal)
            }
            return
        }

        val restSeconds = exercise.restSeconds
        _workoutState.update {
            it.copy(
                completedSetsTotal = nextCompletedTotal,
                isResting = true,
                restTotalSeconds = restSeconds,
                restRemainingSeconds = restSeconds
            )
        }
        startRestCountdown(advanceToNextExercise = isLastSetOfExercise)
    }

    private fun startRestCountdown(advanceToNextExercise: Boolean) {
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            while (_workoutState.value.restRemainingSeconds > 0 && _workoutState.value.isResting) {
                delay(1000L)
                val nextSec = (_workoutState.value.restRemainingSeconds - 1).coerceAtLeast(0)
                _workoutState.update { it.copy(restRemainingSeconds = nextSec) }
                if (nextSec in 1..3) audioService.playTick() else if (nextSec == 0) audioService.playBeep()
            }
            advanceAfterRest(advanceToNextExercise)
        }
    }

    fun addRestSeconds(seconds: Int = 15) {
        _workoutState.update { state ->
            if (!state.isResting) state
            else state.copy(
                restRemainingSeconds = state.restRemainingSeconds + seconds,
                restTotalSeconds = maxOf(state.restTotalSeconds, state.restRemainingSeconds + seconds)
            )
        }
    }

    fun skipRest() {
        val state = _workoutState.value
        val exercise = state.currentExercise ?: return
        val advanceToNextExercise = state.currentSet >= exercise.sets
        restTimerJob?.cancel()
        advanceAfterRest(advanceToNextExercise)
    }

    private fun advanceAfterRest(advanceToNextExercise: Boolean) {
        _workoutState.update { state ->
            if (!state.isActive || state.isFinished) return@update state
            if (advanceToNextExercise) {
                val nextIdx = (state.currentExerciseIndex + 1).coerceAtMost(state.exercises.lastIndex)
                state.copy(currentExerciseIndex = nextIdx, currentSet = 1, isResting = false, restRemainingSeconds = 0)
            } else {
                state.copy(currentSet = state.currentSet + 1, isResting = false, restRemainingSeconds = 0)
            }
        }
    }

    fun exitWorkout() {
        cancelTimers()
        audioService.stopCoach()
        _workoutState.value = ActiveWorkoutState()
    }

    fun startYogaFlow(flowId: String) {
        val flow = YogaData.findFlow(flowId) ?: return
        val poses = YogaData.posesForFlow(flow)
        if (poses.isEmpty()) return
        startYogaSequence(flow.name, poses)
    }

    fun startSingleYogaPose(poseId: String) {
        val pose = YogaData.findPose(poseId) ?: return
        startYogaSequence(pose.name, listOf(pose))
    }

    private fun startYogaSequence(flowName: String, poses: List<YogaPose>) {
        cancelTimers()
        audioService.stopCoach()
        val first = poses.first()
        _yogaState.value = ActiveYogaState(
            isActive = true,
            flowName = flowName,
            poses = poses,
            currentPoseIndex = 0,
            currentSide = 0,
            remainingSeconds = first.holdSeconds,
            totalPoseSeconds = first.holdSeconds,
            isPaused = false,
            isFinished = false,
            elapsedSeconds = 0
        )
        startYogaTicker()
    }

    private fun startYogaTicker() {
        yogaTimerJob?.cancel()
        yogaTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _yogaState.value
                if (!state.isActive || state.isPaused || state.isFinished) continue
                val pose = state.currentPose ?: continue
                val nextRemaining = (state.remainingSeconds - 1).coerceAtLeast(0)
                if (nextRemaining in 1..2) audioService.playTick()
                if (nextRemaining > 0) {
                    _yogaState.update { it.copy(remainingSeconds = nextRemaining, elapsedSeconds = it.elapsedSeconds + 1) }
                } else {
                    audioService.playBeep()
                    advanceYogaStep(pose, state)
                }
            }
        }
    }

    fun toggleYogaPause() { _yogaState.update { it.copy(isPaused = !it.isPaused) } }

    fun skipYogaPose() {
        val state = _yogaState.value
        val pose = state.currentPose ?: return
        advanceYogaStep(pose, state)
    }

    private fun advanceYogaStep(pose: YogaPose, state: ActiveYogaState) {
        if (pose.isBilateral && state.currentSide == 0) {
            _yogaState.update {
                it.copy(
                    currentSide = 1,
                    remainingSeconds = pose.holdSeconds,
                    totalPoseSeconds = pose.holdSeconds,
                    elapsedSeconds = it.elapsedSeconds + 1
                )
            }
            return
        }
        if (state.currentPoseIndex < state.poses.lastIndex) {
            val nextIdx = state.currentPoseIndex + 1
            val nextPose = state.poses[nextIdx]
            _yogaState.update {
                it.copy(
                    currentPoseIndex = nextIdx,
                    currentSide = 0,
                    remainingSeconds = nextPose.holdSeconds,
                    totalPoseSeconds = nextPose.holdSeconds,
                    elapsedSeconds = it.elapsedSeconds + 1
                )
            }
        } else {
            yogaTimerJob?.cancel()
            yogaTimerJob = null
            audioService.playWorkoutComplete()
            _yogaState.update { it.copy(isFinished = true, remainingSeconds = 0) }
            viewModelScope.launch {
                val dur = state.elapsedSeconds.coerceAtLeast(30)
                val name = "Yoga: ${state.flowName}"
                repository.logCompletedWorkout(
                    routineName = name,
                    durationSeconds = dur,
                    setsCompleted = state.poses.size
                )
                cloudSyncRepository.logWorkout(name, dur, state.poses.size)
            }
        }
    }

    fun exitYoga() {
        cancelTimers()
        audioService.stopCoach()
        _yogaState.value = ActiveYogaState()
    }

    private fun cancelTimers() {
        restTimerJob?.cancel(); restTimerJob = null
        elapsedJob?.cancel(); elapsedJob = null
        yogaTimerJob?.cancel(); yogaTimerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelCloudListeners()
        cancelTimers()
        audioService.release()
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FormFitViewModel(
                    application = application,
                    cloudSyncRepository = CloudSyncRepository(application)
                )
            }
        }
    }
}
