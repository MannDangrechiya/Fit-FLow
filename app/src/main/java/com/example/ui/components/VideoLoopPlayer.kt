package com.example.ui.components

import android.widget.VideoView
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.FormFitThemeDefaults

@Composable
fun LoopingFormVideoPlayer(
    videoUriString: String,
    onPickAnother: () -> Unit,
    onClearVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var activePlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    val speeds = listOf(0.5f, 0.75f, 1.0f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        tag = videoUriString
                        setVideoURI(videoUriString.toUri())
                        setOnPreparedListener { mp ->
                            activePlayer = mp
                            mp.isLooping = true
                            mp.setVolume(0f, 0f)
                            runCatching {
                                mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
                            }
                            if (isPlaying) start()
                        }
                        setOnErrorListener { _, _, _ -> true }
                    }
                },
                update = { view ->
                    val currentTag = view.tag as? String
                    if (currentTag != videoUriString) {
                        view.tag = videoUriString
                        isPlaying = true
                        view.setVideoURI(videoUriString.toUri())
                    } else {
                        activePlayer?.let { mp ->
                            runCatching {
                                if (isPlaying && !mp.isPlaying) {
                                    mp.start()
                                } else if (!isPlaying && mp.isPlaying) {
                                    mp.pause()
                                }
                                if (mp.isPlaying) {
                                    mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause video" else "Play video",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onClearVideo,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove attached video",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        // Slow-mo speed selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            speeds.forEach { spd ->
                val selected = playbackSpeed == spd
                FilterChip(
                    selected = selected,
                    onClick = { playbackSpeed = spd },
                    label = { Text("${spd}×") },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = onPickAnother,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Replace")
            }
        }
    }
}

@Composable
fun AttachMediaSlotCard(
    expectedVideoPath: String,
    expectedModelPath: String,
    onAttachVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Custom 3D / Video Slot",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Attach a local MP4 clip for 0.5×–1× looping form review.",
                style = MaterialTheme.typography.labelMedium,
                color = FormFitThemeDefaults.colors.textSecondary
            )
            Text(
                text = "Asset slots: $expectedVideoPath · $expectedModelPath",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedButton(
                onClick = onAttachVideo,
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Attach MP4 Form Clip")
            }
        }
    }
}
