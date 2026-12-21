package com.vyrocut.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics

/**
 * Preview transport actions kept separate from the main editor composition.
 *
 * Playback, frame stepping, seeking, and speed persistence remain owned by
 * the editor; this component only presents the existing controls and forwards
 * user actions through explicit callbacks.
 */
/** Returns a stable spoken value for the playback-speed control. */
internal fun editorPlaybackSpeedAccessibilityState(playbackSpeedLabel: String): String {
    val safeLabel = playbackSpeedLabel.trim()
    return safeLabel.ifEmpty { "Unavailable" }
}

@Composable
internal fun RowScope.VyroCutEditorTransportControls(
    hasSelectedClip: Boolean,
    hasClips: Boolean,
    isResolvingFrameStep: Boolean,
    isPlaying: Boolean,
    playbackSpeedLabel: String,
    useSeekOverflowMenu: Boolean,
    onPreviousFrame: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeekForward: () -> Unit,
    onNextFrame: () -> Unit,
    onPlaybackSpeed: () -> Unit,
    onPlayPause: () -> Unit,
) {
        var seekOverflowExpanded by remember(useSeekOverflowMenu) { mutableStateOf(false) }
        val frameStepEnabled = hasSelectedClip && !isResolvingFrameStep

        IconButton(
            onClick = onPreviousFrame,
            enabled = frameStepEnabled,
            modifier = Modifier.size(VyroCutEditorChromeMetrics.CompactIconButtonSizeDp.dp),
        ) {
            Icon(
                Icons.Default.SkipPrevious,
                contentDescription = "Previous frame",
                tint = editorTransportIconTint(frameStepEnabled),
                modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportIconSizeDp.dp),
            )
        }
        if (useSeekOverflowMenu) {
            Box(modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekButtonSizeDp.dp)) {
                IconButton(
                    onClick = { seekOverflowExpanded = true },
                    enabled = hasClips,
                    modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekButtonSizeDp.dp),
                ) {
                    Icon(
                        Icons.Default.MoreHoriz,
                        contentDescription = "More playback controls",
                        tint = editorTransportIconTint(hasClips),
                        modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekIconSizeDp.dp),
                    )
                }
                DropdownMenu(
                    expanded = seekOverflowExpanded,
                    onDismissRequest = { seekOverflowExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Back 5 seconds") },
                        leadingIcon = { Icon(Icons.Default.ArrowBack, contentDescription = null) },
                        enabled = hasClips,
                        onClick = {
                            seekOverflowExpanded = false
                            onSeekBackward()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Forward 5 seconds") },
                        leadingIcon = { Icon(Icons.Default.ArrowForward, contentDescription = null) },
                        enabled = hasClips,
                        onClick = {
                            seekOverflowExpanded = false
                            onSeekForward()
                        },
                    )
                }
            }
        } else {
            IconButton(
                onClick = onSeekBackward,
                enabled = hasClips,
                modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekButtonSizeDp.dp),
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back 5 seconds",
                    tint = editorTransportIconTint(hasClips),
                    modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekIconSizeDp.dp),
                )
            }
            IconButton(
                onClick = onSeekForward,
                enabled = hasClips,
                modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekButtonSizeDp.dp),
            ) {
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = "Forward 5 seconds",
                    tint = editorTransportIconTint(hasClips),
                    modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportSeekIconSizeDp.dp),
                )
            }
        }
        IconButton(
            onClick = onNextFrame,
            enabled = frameStepEnabled,
            modifier = Modifier.size(VyroCutEditorChromeMetrics.CompactIconButtonSizeDp.dp),
        ) {
            Icon(
                Icons.Default.SkipNext,
                contentDescription = "Next frame",
                tint = editorTransportIconTint(frameStepEnabled),
                modifier = Modifier.size(VyroCutEditorChromeMetrics.TransportIconSizeDp.dp),
            )
        }
        TextButton(
            modifier = Modifier.semantics {
                contentDescription = "Playback speed"
                stateDescription = editorPlaybackSpeedAccessibilityState(playbackSpeedLabel)
            },
            onClick = onPlaybackSpeed,
            enabled = hasSelectedClip,
            contentPadding = VyroCutEditorChromeMetrics.PlaybackSpeedButtonContentPadding,
        ) {
            Text(
                playbackSpeedLabel,
                style = VyroCutEditorTransportTypography.PlaybackSpeedLabelStyle,
            )
        }
        FilledTonalButton(
            onClick = onPlayPause,
            enabled = hasSelectedClip,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = VyroCutPalette.Accent,
                contentColor = VyroCutPalette.AccentInk,
            ),
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                if (isPlaying) "Pause" else "Play",
                modifier = Modifier.size(VyroCutEditorChromeMetrics.PlaybackButtonIconSizeDp.dp),
            )
        }
}
