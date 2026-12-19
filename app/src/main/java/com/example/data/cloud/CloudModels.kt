package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activePlanId: String = "v_taper_recomp",
    val heightCm: Double = 173.0,
    val shoulderWidthCm: Double = 112.0,
    val hipWidthCm: Double = 92.0,
    val useKg: Boolean = true,
    val sensitiveJoints: List<String> = emptyList(),
    val bookmarkedIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPersonalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val exerciseId: String = "",
    val bestWeightKg: Double = 0.0,
    val bestReps: Long = 1L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

