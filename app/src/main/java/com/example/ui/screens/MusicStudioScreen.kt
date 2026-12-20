package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.GeneratedTrackUi
import com.example.data.ai.LyriaMode
import com.example.data.ai.MusicGenUiState
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalAiStrings
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.MusicStudioUiState
import java.util.Locale

private data class RideMusicPreset(
    val title: String,
    val prompt: String,
    val icon: ImageVector
)

@Composable
fun MusicStudioScreen(
    musicState: MusicStudioUiState,
    onSelectMode: (LyriaMode) -> Unit,
    onGenerateMusic: (prompt: String, title: String) -> Unit,
    onTogglePlayPause: (GeneratedTrackUi) -> Unit,
    onReplayTrack: (GeneratedTrackUi) -> Unit,
    onStopPlayback: () -> Unit
) {
    val aiStrings = LocalAiStrings.current
    val extra = LocalGigExtraColors.current

    var promptText by rememberSaveable { mutableStateOf("") }
    var selectedTitle by rememberSaveable { mutableStateOf(aiStrings.musicPresetMonsoon) }

    val presets = listOf(
        RideMusicPreset(
            title = aiStrings.musicPresetMonsoon,
            prompt = "Warm chill lo-fi hip hop beat with soft rain ambiance, gentle Rhodes piano, and subtle tabla groove for evening scooter rides",
            icon = Icons.Rounded.WaterDrop
        ),
        RideMusicPreset(
            title = aiStrings.musicPresetPeak,
            prompt = "Energetic upbeat electronic synth-pop instrumental at 124 BPM, crisp drums, motivating bassline for busy delivery peak hours",
            icon = Icons.Rounded.Bolt
        ),
        RideMusicPreset(
            title = aiStrings.musicPresetMorning,
            prompt = "Fresh uplifting acoustic guitar and mellow flute instrumental, sunny morning Indian indie vibe, positive energy",
            icon = Icons.Rounded.WbSunny
        ),
        RideMusicPreset(
            title = aiStrings.musicPresetChai,
            prompt = "Relaxing acoustic fingerstyle guitar with warm ambient pads and light percussion for a peaceful chai break",
            icon = Icons.Rounded.Coffee
        )
    )

    val isGenerating = musicState.genState is MusicGenUiState.Loading

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Generator Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            ) {
                Text(
                    text = aiStrings.musicStudioSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                // Mode Switch: lyria-3-clip-preview vs lyria-3-pro-preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LyriaMode.entries.forEach { mode ->
                        val selected = musicState.selectedMode == mode
                        val label = if (mode == LyriaMode.CLIP) aiStrings.musicClipModeLabel else aiStrings.musicFullModeLabel
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMode(mode) },
                            label = {
                                Column {
                                    Text(label, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = mode.modelId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("music_mode_${mode.name}")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets) { preset ->
                        AssistChip(
                            onClick = {
                                selectedTitle = preset.title
                                promptText = preset.prompt
                            },
                            label = { Text(preset.title) },
                            leadingIcon = {
                                Icon(preset.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    label = { Text(aiStrings.musicPromptLabel) },
                    placeholder = { Text(aiStrings.musicPromptPlaceholder) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("music_prompt_input")
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val effectivePrompt = promptText.ifBlank { presets.first().prompt }
                        val effectiveTitle = if (promptText.isBlank()) presets.first().title else selectedTitle
                        onGenerateMusic(effectivePrompt, effectiveTitle)
                    },
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("music_generate_btn")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(aiStrings.musicGeneratingLabel)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(aiStrings.musicGenerateBtn)
                    }
                }
            }
        }

        // Error Card if Generation/Playback Fails
        if (musicState.genState is MusicGenUiState.Error) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = musicState.genState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val effectivePrompt = promptText.ifBlank { presets.first().prompt }
                            onGenerateMusic(effectivePrompt, selectedTitle)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(aiStrings.retryLabel)
                    }
                }
            }
        }

        // Active Player Banner
        val activeTrack = musicState.tracks.firstOrNull { it.id == musicState.playingTrackId }
        if (activeTrack != null) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = extra.profit.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(extra.profit.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = activeTrack.title, tint = extra.profit)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeTrack.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeTrack.modelId} • ${formatMs(musicState.playbackPositionMs)} / ${formatMs(musicState.playbackDurationMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onTogglePlayPause(activeTrack) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (musicState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (musicState.isPlaying) aiStrings.musicPauseLabel else aiStrings.musicPlayLabel
                            )
                        }
                        IconButton(
                            onClick = { onReplayTrack(activeTrack) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = aiStrings.musicReplayLabel)
                        }
                        IconButton(
                            onClick = onStopPlayback,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Stop")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { musicState.playbackProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extra.profit
                    )
                }
            }
        }

        // Track List or Empty State
        if (musicState.tracks.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = aiStrings.musicEmptyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = aiStrings.musicEmptySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "${aiStrings.musicGeneratedTracksLabel} (${musicState.tracks.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(musicState.tracks, key = { it.id }) { track ->
                val isCurrent = musicState.playingTrackId == track.id
                val isPlayingThis = isCurrent && musicState.isPlaying
                GlassCard(
                    onClick = { onTogglePlayPause(track) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlayingThis) aiStrings.musicPauseLabel else aiStrings.musicPlayLabel,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${track.modelId} • ${track.mimeType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", min, sec)
}
