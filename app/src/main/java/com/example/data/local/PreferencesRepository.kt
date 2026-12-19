package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.JointId
import com.example.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.formFitDataStore: DataStore<Preferences> by preferencesDataStore(name = "formfit_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val USE_KG = booleanPreferencesKey("use_kg")
        val HEIGHT_CM = floatPreferencesKey("height_cm")
        val SHOULDER_CM = floatPreferencesKey("shoulder_cm")
        val HIP_CM = floatPreferencesKey("hip_cm")
        val WEEKLY_TARGET = intPreferencesKey("weekly_target")
        val INITIAL_SEEDED = booleanPreferencesKey("initial_seeded")
        val SENSITIVE_JOINTS = stringPreferencesKey("sensitive_joints")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_plan_id")
        val BOOKMARKED_IDS = stringPreferencesKey("bookmarked_ids")
        val CUSTOM_VIDEOS = stringPreferencesKey("custom_videos")
    }

    val settingsFlow: Flow<UserSettings> = context.formFitDataStore.data.map { prefs ->
        val rawJoints = prefs[Keys.SENSITIVE_JOINTS].orEmpty()
        val parsedJoints = rawJoints.split(",")
            .mapNotNull { token -> JointId.entries.firstOrNull { it.name == token } }
            .toSet()
        val parsedBookmarks = prefs[Keys.BOOKMARKED_IDS].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()
        val parsedVideos = prefs[Keys.CUSTOM_VIDEOS].orEmpty()
            .split("\n")
            .mapNotNull { line ->
                val idx = line.indexOf('=')
                if (idx > 0) line.substring(0, idx) to line.substring(idx + 1) else null
            }
            .toMap()

        UserSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            useKg = prefs[Keys.USE_KG] ?: true,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 172.7f,
            shoulderWidthCm = prefs[Keys.SHOULDER_CM] ?: 117f,
            hipWidthCm = prefs[Keys.HIP_CM] ?: 86f,
            weeklyTarget = prefs[Keys.WEEKLY_TARGET] ?: 5,
            sensitiveJoints = parsedJoints,
            activePlanId = prefs[Keys.ACTIVE_PLAN_ID] ?: "v_taper_recomp",
            bookmarkedIds = parsedBookmarks,
            customVideoUris = parsedVideos
        )
    }

    val isSeededFlow: Flow<Boolean> = context.formFitDataStore.data.map { prefs ->
        prefs[Keys.INITIAL_SEEDED] ?: false
    }

    suspend fun markSeeded() {
        context.formFitDataStore.edit { it[Keys.INITIAL_SEEDED] = true }
    }

    suspend fun completeOnboarding(heightCm: Float) {
        context.formFitDataStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.HEIGHT_CM] = heightCm
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.formFitDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.formFitDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.formFitDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setUseKg(useKg: Boolean) {
        context.formFitDataStore.edit { it[Keys.USE_KG] = useKg }
    }

    suspend fun setHeightCm(heightCm: Float) {
        context.formFitDataStore.edit { it[Keys.HEIGHT_CM] = heightCm.coerceIn(100f, 250f) }
    }

    suspend fun setShoulderWidthCm(cm: Float) {
        context.formFitDataStore.edit { it[Keys.SHOULDER_CM] = cm.coerceIn(90f, 150f) }
    }

    suspend fun setHipWidthCm(cm: Float) {
        context.formFitDataStore.edit { it[Keys.HIP_CM] = cm.coerceIn(65f, 120f) }
    }

    suspend fun toggleSensitiveJoint(joint: JointId) {
        context.formFitDataStore.edit { prefs ->
            val current = prefs[Keys.SENSITIVE_JOINTS].orEmpty()
                .split(",")
                .mapNotNull { token -> JointId.entries.firstOrNull { it.name == token } }
                .toMutableSet()
            if (joint in current) current.remove(joint) else current.add(joint)
            prefs[Keys.SENSITIVE_JOINTS] = current.joinToString(",") { it.name }
        }
    }

    suspend fun setActivePlanId(planId: String) {
        context.formFitDataStore.edit { it[Keys.ACTIVE_PLAN_ID] = planId }
    }

    suspend fun toggleBookmark(exerciseId: String) {
        context.formFitDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS].orEmpty()
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            if (exerciseId in current) current.remove(exerciseId) else current.add(exerciseId)
            prefs[Keys.BOOKMARKED_IDS] = current.joinToString(",")
        }
    }

    suspend fun setCustomVideoUri(exerciseId: String, uri: String?) {
        context.formFitDataStore.edit { prefs ->
            val map = prefs[Keys.CUSTOM_VIDEOS].orEmpty()
                .split("\n")
                .mapNotNull { line ->
                    val idx = line.indexOf('=')
                    if (idx > 0) line.substring(0, idx) to line.substring(idx + 1) else null
                }
                .toMap()
                .toMutableMap()
            if (uri.isNullOrBlank()) map.remove(exerciseId) else map[exerciseId] = uri
            prefs[Keys.CUSTOM_VIDEOS] = map.entries.joinToString("\n") { "${it.key}=${it.value}" }
        }
    }

    suspend fun clearAll() {
        context.formFitDataStore.edit {
            it.clear()
            it[Keys.INITIAL_SEEDED] = true
        }
    }
}
