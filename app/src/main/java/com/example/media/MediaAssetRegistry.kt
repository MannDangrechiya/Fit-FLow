package com.example.media

import com.example.model.ExerciseMediaMeta
import com.example.model.MediaSourceType

object MediaAssetRegistry {
    /**
     * Resolves canonical asset naming conventions and any user-attached local/HTTPS form video URI.
     * Priority order:
     *   1. User-attached or remote MP4 video (looping slow-mo playback)
     *   2. Bundled GLB 3D model path convention (assets/models/{id}.glb)
     *   3. Interactive Front/Back Anatomy Heat-Map & Kinematic Loop (always available offline)
     */
    fun resolve(exerciseId: String, customVideoUris: Map<String, String>): ExerciseMediaMeta {
        val attached = customVideoUris[exerciseId]
        val source = when {
            !attached.isNullOrBlank() -> MediaSourceType.LOCAL_OR_REMOTE_VIDEO
            else -> MediaSourceType.NONE
        }
        return ExerciseMediaMeta(
            exerciseId = exerciseId,
            expectedVideoAsset = "assets/videos/$exerciseId.mp4",
            expectedModelAsset = "assets/models/$exerciseId.glb",
            customVideoUri = attached,
            sourceType = source
        )
    }
}
