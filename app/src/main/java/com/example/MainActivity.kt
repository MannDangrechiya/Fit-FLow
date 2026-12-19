package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.FullExerciseCatalog
import com.example.data.TrainingPlansData
import com.example.data.YogaData
import com.example.data.cloud.signOutUser
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExerciseDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkoutPlayerScreen
import com.example.ui.screens.YogaPlayerScreen
import com.example.ui.screens.YogaPoseDetailScreen
import com.example.ui.screens.YogaScreen
import com.example.ui.theme.FormFitTheme
import com.example.ui.theme.FormFitThemeDefaults
import com.example.viewmodel.FormFitViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private object Routes {
    const val HOME = "home"
    const val PLANS = "plans"
    const val YOGA = "yoga"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val DETAIL = "exercise/{exerciseId}"
    const val YOGA_DETAIL = "yoga_pose/{poseId}"
    const val WORKOUT = "workout"
    const val YOGA_PLAYER = "yoga_player"

    fun detail(exerciseId: String) = "exercise/$exerciseId"
    fun yogaDetail(poseId: String) = "yoga_pose/$poseId"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    NavTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(Routes.PLANS, "Plans", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_plans"),
    NavTab(Routes.YOGA, "Yoga", Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement, "nav_yoga"),
    NavTab(Routes.PROGRESS, "Progress", Icons.Rounded.Insights, Icons.Outlined.Insights, "nav_progress"),
    NavTab(Routes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FormFitApp()
        }
    }
}

@Composable
fun FormFitApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        FormFitTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = user.uid
        val context = LocalContext.current
        val application = context.applicationContext as android.app.Application
        key(uid) {
            val vm: FormFitViewModel = viewModel(
                key = uid,
                factory = FormFitViewModel.factory(application)
            )
            FormFitAuthenticatedApp(
                vm = vm,
                accountName = user.displayName.orEmpty(),
                accountEmail = user.email.orEmpty(),
                onSignOutComplete = { currentUser = null }
            )
        }
    }
}

@Composable
private fun FormFitAuthenticatedApp(
    vm: FormFitViewModel,
    accountName: String,
    accountEmail: String,
    onSignOutComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isInitialized by vm.isInitialized.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val syncStatus by vm.syncStatus.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val weightHistory by vm.weightHistory.collectAsStateWithLifecycle()
    val weeklyMuscleLoad by vm.weeklyMuscleLoad.collectAsStateWithLifecycle()
    val customRoutines by vm.customRoutines.collectAsStateWithLifecycle()
    val personalRecords by vm.personalRecords.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedEquipment by vm.selectedEquipment.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val onlyBookmarked by vm.onlyBookmarked.collectAsStateWithLifecycle()
    val workoutState by vm.workoutState.collectAsStateWithLifecycle()
    val yogaState by vm.yogaState.collectAsStateWithLifecycle()
    val isSpeaking by vm.isSpeaking.collectAsStateWithLifecycle()

    FormFitTheme(darkTheme = settings.darkMode) {
        if (!isInitialized) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@FormFitTheme
        }

        if (!settings.onboardingCompleted) {
            OnboardingScreen(
                initialHeightCm = settings.heightCm,
                onFinish = { heightCm, weightKg ->
                    vm.completeOnboarding(heightCm, weightKg)
                }
            )
            return@FormFitTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val showChrome = currentRoute == Routes.HOME ||
            currentRoute == Routes.PLANS ||
            currentRoute == Routes.YOGA ||
            currentRoute == Routes.PROGRESS ||
            currentRoute == Routes.SETTINGS

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val activePlan = TrainingPlansData.findById(settings.activePlanId)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val contentHost: @Composable (PaddingValues) -> Unit = { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    enterTransition = {
                        fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))
                    },
                    exitTransition = {
                        fadeOut(tween(180))
                    },
                    popEnterTransition = {
                        fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))
                    },
                    popExitTransition = {
                        fadeOut(tween(180))
                    }
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            progress = progress,
                            activePlan = activePlan,
                            exercises = vm.allExercises,
                            selectedCategory = selectedCategory,
                            selectedEquipment = selectedEquipment,
                            searchQuery = searchQuery,
                            onlyBookmarked = onlyBookmarked,
                            bookmarkedIds = settings.bookmarkedIds,
                            onSelectCategory = vm::selectCategory,
                            onSelectEquipment = vm::selectEquipment,
                            onSearchChange = vm::updateSearchQuery,
                            onToggleOnlyBookmarked = vm::toggleOnlyBookmarked,
                            onToggleBookmark = vm::toggleBookmark,
                            onOpenPlans = { navigateToTab(Routes.PLANS) },
                            onStartWorkout = {
                                vm.startRoutineWorkout()
                                navController.navigate(Routes.WORKOUT)
                            },
                            onExerciseClick = { id ->
                                navController.navigate(Routes.detail(id))
                            },
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.PLANS) {
                        PlansScreen(
                            plans = vm.allPlans,
                            activePlanId = settings.activePlanId,
                            customRoutines = customRoutines,
                            allExercises = vm.allExercises,
                            onSelectPlan = vm::selectPlan,
                            onStartPlanDay = { day ->
                                vm.startPlanDayWorkout(day)
                                navController.navigate(Routes.WORKOUT)
                            },
                            onStartYogaFlow = { flowId ->
                                vm.startYogaFlow(flowId)
                                navController.navigate(Routes.YOGA_PLAYER)
                            },
                            onSaveCustomRoutine = vm::saveCustomRoutine,
                            onStartCustomRoutine = { routine ->
                                vm.startCustomRoutine(routine)
                                navController.navigate(Routes.WORKOUT)
                            },
                            onDeleteCustomRoutine = vm::deleteCustomRoutine,
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.YOGA) {
                        YogaScreen(
                            flows = vm.allYogaFlows,
                            poses = vm.allYogaPoses,
                            onStartFlow = { flowId ->
                                vm.startYogaFlow(flowId)
                                navController.navigate(Routes.YOGA_PLAYER)
                            },
                            onPoseClick = { poseId ->
                                navController.navigate(Routes.yogaDetail(poseId))
                            },
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.PROGRESS) {
                        ProgressScreen(
                            progress = progress,
                            weightHistory = weightHistory,
                            weeklyMuscleLoad = weeklyMuscleLoad,
                            settings = settings,
                            onLogWeight = vm::logWeight,
                            onUpdateWeight = vm::updateWeightEntry,
                            onUpdateShoulder = vm::updateShoulderWidth,
                            onUpdateHip = vm::updateHipWidth,
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            accountName = accountName,
                            accountEmail = accountEmail,
                            syncStatus = syncStatus,
                            onSyncNow = vm::syncNow,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onBeforeSignOut = vm::cancelCloudListeners,
                                    onSignOutComplete = onSignOutComplete
                                )
                            },
                            onToggleDarkMode = vm::toggleDarkMode,
                            onToggleSound = vm::toggleSound,
                            onToggleVoice = vm::toggleVoice,
                            onSetUseKg = vm::setUseKg,
                            onUpdateHeightCm = vm::updateHeightCm,
                            onToggleSensitiveJoint = vm::toggleSensitiveJoint,
                            onResetAllData = vm::resetAllData,
                            isSignedIn = true,
                            contentPadding = innerPadding
                        )
                    }

                    composable(
                        route = Routes.DETAIL,
                        arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
                    ) { entry ->
                        val id = entry.arguments?.getString("exerciseId").orEmpty()
                        val exercise = FullExerciseCatalog.findById(id) ?: FullExerciseCatalog.extendedExercises.first()
                        ExerciseDetailScreen(
                            exercise = exercise,
                            isSpeaking = isSpeaking,
                            voiceEnabled = settings.voiceEnabled,
                            sensitiveJoints = settings.sensitiveJoints,
                            isBookmarked = exercise.id in settings.bookmarkedIds,
                            personalRecord = personalRecords[exercise.id],
                            useKg = settings.useKg,
                            customVideoUri = settings.customVideoUris[exercise.id],
                            onBack = {
                                vm.stopCoach()
                                navController.popBackStack()
                            },
                            onToggleCoach = { vm.playCoach(exercise) },
                            onToggleBookmark = { vm.toggleBookmark(exercise.id) },
                            onSavePr = { weightKg, reps -> vm.savePersonalRecord(exercise.id, weightKg, reps) },
                            onAttachVideoUri = { uri -> vm.setCustomVideoUri(exercise.id, uri) },
                            onSwapExercise = { swapId ->
                                vm.stopCoach()
                                navController.navigate(Routes.detail(swapId))
                            },
                            onStartExercise = {
                                vm.stopCoach()
                                vm.startSingleExerciseWorkout(exercise.id)
                                navController.navigate(Routes.WORKOUT)
                            }
                        )
                    }

                    composable(
                        route = Routes.YOGA_DETAIL,
                        arguments = listOf(navArgument("poseId") { type = NavType.StringType })
                    ) { entry ->
                        val id = entry.arguments?.getString("poseId").orEmpty()
                        val pose = YogaData.findPose(id) ?: YogaData.poses.first()
                        YogaPoseDetailScreen(
                            pose = pose,
                            isSpeaking = isSpeaking,
                            voiceEnabled = settings.voiceEnabled,
                            sensitiveJoints = settings.sensitiveJoints,
                            onBack = {
                                vm.stopCoach()
                                navController.popBackStack()
                            },
                            onToggleCoach = { vm.playCoachScript(pose.coachScript) },
                            onStartPose = {
                                vm.stopCoach()
                                vm.startSingleYogaPose(pose.id)
                                navController.navigate(Routes.YOGA_PLAYER)
                            }
                        )
                    }

                    composable(Routes.WORKOUT) {
                        WorkoutPlayerScreen(
                            state = workoutState,
                            isSpeaking = isSpeaking,
                            voiceEnabled = settings.voiceEnabled,
                            onCompleteSet = vm::completeSet,
                            onAddRest = { vm.addRestSeconds(15) },
                            onSkipRest = vm::skipRest,
                            onToggleCoach = vm::playCoach,
                            onExit = {
                                vm.exitWorkout()
                                navController.popBackStack(Routes.HOME, inclusive = false)
                            },
                            onFinishToProgress = {
                                vm.exitWorkout()
                                navController.popBackStack(Routes.HOME, inclusive = false)
                                navigateToTab(Routes.PROGRESS)
                            }
                        )
                    }

                    composable(Routes.YOGA_PLAYER) {
                        YogaPlayerScreen(
                            state = yogaState,
                            isSpeaking = isSpeaking,
                            voiceEnabled = settings.voiceEnabled,
                            onTogglePause = vm::toggleYogaPause,
                            onSkip = vm::skipYogaPose,
                            onToggleCoach = vm::playCoachScript,
                            onExit = {
                                vm.exitYoga()
                                navController.popBackStack(Routes.YOGA, inclusive = false)
                            }
                        )
                    }
                }
            }

            if (useRail && showChrome) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.safeDrawing
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    ScaledNavIcon(
                                        icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        label = tab.label,
                                        selected = selected
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = FormFitThemeDefaults.colors.textSecondary,
                                    unselectedTextColor = FormFitThemeDefaults.colors.textSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        content = contentHost
                    )
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (showChrome) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars,
                                tonalElevation = 0.dp
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab.route) },
                                        icon = {
                                            ScaledNavIcon(
                                                icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                label = tab.label,
                                                selected = selected
                                            )
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = FormFitThemeDefaults.colors.textSecondary,
                                            unselectedTextColor = FormFitThemeDefaults.colors.textSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    },
                    content = contentHost
                )
            }
        }
    }
}

@Composable
private fun ScaledNavIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.15f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )
    Icon(
        imageVector = icon,
        contentDescription = label,
        modifier = Modifier
            .size(24.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    )
}
