package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.model.CustomRoutine
import com.example.model.PersonalRecord
import com.example.model.UserSettings
import com.example.model.WeightPoint
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun observeProfile(): Flow<CloudUserProfile?> = flow {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            path = userDocRef.path

            val subcollections = listOf("personalRecords", "workouts", "customRoutines", "weights")
            for (sub in subcollections) {
                val snap = userDocRef.collection(sub).get().await()
                for (chunk in snap.documents.chunked(400)) {
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userDocRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProfile(settings: UserSettings): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()

            val joints = settings.sensitiveJoints.map { it.name }.take(8)
            val bookmarks = settings.bookmarkedIds.toList().take(100)
            val height = settings.heightCm.toDouble().coerceIn(100.0, 260.0)
            val shoulder = settings.shoulderWidthCm.toDouble().coerceIn(0.0, 250.0)
            val hip = settings.hipWidthCm.toDouble().coerceIn(0.0, 250.0)
            val planId = settings.activePlanId.ifBlank { "v_taper_recomp" }.take(64)

            if (existing.exists()) {
                val updatePayload = mapOf(
                    "activePlanId" to planId,
                    "heightCm" to height,
                    "shoulderWidthCm" to shoulder,
                    "hipWidthCm" to hip,
                    "useKg" to settings.useKg,
                    "sensitiveJoints" to joints,
                    "bookmarkedIds" to bookmarks,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "userId" to uid,
                    "activePlanId" to planId,
                    "heightCm" to height,
                    "shoulderWidthCm" to shoulder,
                    "hipWidthCm" to hip,
                    "useKg" to settings.useKg,
                    "sensitiveJoints" to joints,
                    "bookmarkedIds" to bookmarks,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logWorkout(routineName: String, durationSeconds: Int, setsCompleted: Int): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "routineName" to routineName.trim().ifBlank { "Workout" }.take(120),
                "durationSeconds" to durationSeconds.coerceIn(0, 86400).toLong(),
                "setsCompleted" to setsCompleted.coerceIn(0, 500).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertPersonalRecord(exerciseId: String, weightKg: Float, reps: Int): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/personalRecords/$exerciseId"
        return try {
            val uid = requireUserId()
            val safeId = exerciseId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
            require(safeId.isNotBlank()) { "Exercise ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("personalRecords").document(safeId)
            path = docRef.path
            val existing = docRef.get().await()
            val clampedWeight = weightKg.toDouble().coerceIn(0.0, 1000.0)
            val clampedReps = reps.coerceIn(1, 500).toLong()

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "bestWeightKg" to clampedWeight,
                        "bestReps" to clampedReps,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "exerciseId" to safeId,
                        "bestWeightKg" to clampedWeight,
                        "bestReps" to clampedReps,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncCustomRoutine(localId: Long, name: String, exerciseIds: List<String>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customRoutines"
        return try {
            val uid = requireUserId()
            val cleanedIds = exerciseIds.filter { it.isNotBlank() }.take(30)
            require(cleanedIds.isNotEmpty()) { "Routine must contain at least one exercise" }
            val docId = "routine_$localId"
            val docRef = db.collection("users").document(uid).collection("customRoutines").document(docId)
            path = docRef.path
            val existing = docRef.get().await()
            val cleanedName = name.trim().ifBlank { "My Routine" }.take(80)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to cleanedName,
                        "exerciseIds" to cleanedIds,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanedName,
                        "exerciseIds" to cleanedIds,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncWeightEntry(weightKg: Float, label: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/weights"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("weights").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "weightKg" to weightKg.toDouble().coerceIn(20.0, 400.0),
                    "label" to label.trim().ifBlank { "Log" }.take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun pushSnapshotToCloud(
        settings: UserSettings,
        personalRecords: Map<String, PersonalRecord>,
        customRoutines: List<CustomRoutine>,
        latestWeight: WeightPoint?
    ): Result<Unit> {
        upsertProfile(settings).onFailure { return Result.failure(it) }
        personalRecords.values.forEach { pr ->
            upsertPersonalRecord(pr.exerciseId, pr.bestWeightKg, pr.bestReps)
                .onFailure { return Result.failure(it) }
        }
        customRoutines.forEach { routine ->
            syncCustomRoutine(routine.id, routine.name, routine.exerciseIds)
                .onFailure { return Result.failure(it) }
        }
        if (latestWeight != null) {
            syncWeightEntry(latestWeight.weightKg, latestWeight.label)
                .onFailure { return Result.failure(it) }
        }
        return Result.success(Unit)
    }
}
