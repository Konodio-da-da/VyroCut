package com.vyrocut.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
internal fun StickerOverlaysPanel(
    selectedClip: EditClip?,
    selectedStickerPosition: ClipStickerPosition,
    selectedStickerLayerIndex: Int,
    onSelectStickerLayer: (Int) -> Unit,
    onDuplicateSticker: (Int) -> Unit,
    onMoveStickerLayer: (Int, ClipStickerLayerMoveDirection) -> Unit,
    onPositionSelected: (ClipStickerPosition) -> Unit,
    onAddSticker: (String, String?) -> Unit,
    onRemoveSticker: (Int) -> Unit,
    onResetAppearance: (Int) -> Unit,
    onResetFades: (Int) -> Unit,
    onScaleChange: (Int, Float) -> Unit,
    onRotationChange: (Int, Float) -> Unit,
    onOpacityChange: (Int, Float) -> Unit,
    onFadeInChange: (Int, Long) -> Unit,
    onFadeOutChange: (Int, Long) -> Unit,
    onTimingChange: (Int, Long?, Long?) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth()
            .background(
                VyroCutPalette.Surface,
                RoundedCornerShape(VyroCutShapes.CompactPanelCornerDp.dp),
            )
            .padding(
                horizontal = VyroCutStickerPanelMetrics.HorizontalPaddingDp.dp,
                vertical = VyroCutStickerPanelMetrics.VerticalPaddingDp.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(VyroCutSpacing.SmallDp.dp),
    ) {
        Text(
            "STICKER OVERLAYS",
            color = VyroCutPalette.TextPrimary,
            fontSize = VyroCutTypography.LabelSp.sp,
            fontWeight = VyroCutTypography.StrongWeight,
        )
        if (selectedClip == null) {
            Text(
                "Select a video clip before adding a sticker.",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.CaptionSp.sp,
            )
        } else {
            Text(
                "Choose a position, then tap a built-in vector sticker or emoji to add it from the playhead to the clip end.",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.CaptionSp.sp,
            )
            StickerPositionPicker(
                selectedPosition = selectedStickerPosition,
                onPositionSelected = onPositionSelected,
            )
            StickerAssetPicker(
                enabled = selectedClip.allStickerOverlays.size < MAX_CLIP_STICKER_OVERLAYS,
                onAddSticker = onAddSticker,
            )
            StickerQuickEmojiPicker(
                enabled = selectedClip.allStickerOverlays.size < MAX_CLIP_STICKER_OVERLAYS,
                onAddSticker = { symbol -> onAddSticker(symbol, null) },
            )
            StickerLayersEditor(
                clip = selectedClip,
                selectedLayerIndex = selectedStickerLayerIndex,
                onSelectStickerLayer = onSelectStickerLayer,
                onDuplicateSticker = onDuplicateSticker,
                onMoveStickerLayer = onMoveStickerLayer,
                onRemoveSticker = onRemoveSticker,
                onResetAppearance = onResetAppearance,
                onResetFades = onResetFades,
                onScaleChange = onScaleChange,
                onRotationChange = onRotationChange,
                onOpacityChange = onOpacityChange,
                onFadeInChange = onFadeInChange,
                onFadeOutChange = onFadeOutChange,
                onTimingChange = onTimingChange,
            )
            Text(
                "IN/OUT handles stay ordered • Survives split, trim, save and MP4 export",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
        }
    }
}

@Composable
private fun StickerPositionPicker(
    selectedPosition: ClipStickerPosition,
    onPositionSelected: (ClipStickerPosition) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(VyroCutStickerPanelMetrics.ChipGapDp.dp),
    ) {
        ClipStickerPosition.values().forEach { position ->
            FilterChip(
                selected = selectedPosition == position,
                onClick = { onPositionSelected(position) },
                label = {
                    Text(
                        position.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
                        fontSize = VyroCutTypography.ToolLabelSp.sp,
                    )
                },
            )
        }
    }
}

@Composable
private fun StickerAssetPicker(
    enabled: Boolean,
    onAddSticker: (String, String?) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(ClipStickerCategory.ALL) }
    Column(verticalArrangement = Arrangement.spacedBy(VyroCutSpacing.XSmallDp.dp)) {
        Text(
            "BUILT-IN VECTOR PACK · ${clipStickerAssetCountForCategory(ClipStickerCategory.ALL)}",
            color = VyroCutPalette.TextMuted,
            fontSize = VyroCutTypography.ToolLabelSp.sp,
            fontWeight = VyroCutTypography.StrongWeight,
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VyroCutStickerPanelMetrics.ChipGapDp.dp),
        ) {
            clipStickerCategories().forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            "${category.label} · ${clipStickerAssetCountForCategory(category)}",
                            fontSize = VyroCutTypography.ToolLabelSp.sp,
                        )
                    },
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VyroCutStickerPanelMetrics.ChipGapDp.dp),
        ) {
            clipStickerAssetsForCategory(selectedCategory).forEach { asset ->
                FilterChip(
                    selected = false,
                    onClick = { onAddSticker(asset.fallbackSymbol, asset.id) },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(VyroCutSpacing.XSmallDp.dp),
                        ) {
                            Image(
                                painter = painterResource(id = asset.drawableResId),
                                contentDescription = asset.label,
                                modifier = Modifier.size(VyroCutStickerPanelMetrics.AssetIconSizeDp.dp),
                            )
                            Text(asset.label, fontSize = VyroCutTypography.ToolLabelSp.sp)
                        }
                    },
                    enabled = enabled,
                )
            }
        }
    }
}

@Composable
private fun StickerQuickEmojiPicker(
    enabled: Boolean,
    onAddSticker: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(VyroCutSpacing.XSmallDp.dp)) {
        Text(
            "QUICK EMOJI",
            color = VyroCutPalette.TextMuted,
            fontSize = VyroCutTypography.ToolLabelSp.sp,
            fontWeight = VyroCutTypography.StrongWeight,
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VyroCutStickerPanelMetrics.ChipGapDp.dp),
        ) {
            listOf("⭐", "❤️", "🔥", "😂", "😎", "✨", "🎉", "🚀", "💯", "👏").forEach { symbol ->
                FilterChip(
                    selected = false,
                    onClick = { onAddSticker(symbol) },
                    label = {
                        Text(
                            symbol,
                            fontSize = VyroCutStickerPanelMetrics.SymbolChipFontSizeSp.sp,
                        )
                    },
                    enabled = enabled,
                )
            }
        }
    }
}

@Composable
private fun StickerLayersEditor(
    clip: EditClip,
    selectedLayerIndex: Int,
    onSelectStickerLayer: (Int) -> Unit,
    onDuplicateSticker: (Int) -> Unit,
    onMoveStickerLayer: (Int, ClipStickerLayerMoveDirection) -> Unit,
    onRemoveSticker: (Int) -> Unit,
    onResetAppearance: (Int) -> Unit,
    onResetFades: (Int) -> Unit,
    onScaleChange: (Int, Float) -> Unit,
    onRotationChange: (Int, Float) -> Unit,
    onOpacityChange: (Int, Float) -> Unit,
    onFadeInChange: (Int, Long) -> Unit,
    onFadeOutChange: (Int, Long) -> Unit,
    onTimingChange: (Int, Long?, Long?) -> Unit,
) {
    Text(
        "ADDED • ${clip.allStickerOverlays.size}/${MAX_CLIP_STICKER_OVERLAYS}",
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.ToolLabelSp.sp,
        fontWeight = VyroCutTypography.StrongWeight,
    )
    Text(
        "Stack order: first is behind • last is in front",
        color = VyroCutPalette.TextMuted,
        fontSize = VyroCutTypography.CaptionSp.sp,
    )
    if (clip.allStickerOverlays.isEmpty()) {
        Text(
            "No stickers on this clip yet.",
            color = VyroCutPalette.TextMuted,
            fontSize = VyroCutTypography.CaptionSp.sp,
        )
    } else {
        clip.allStickerOverlays.forEachIndexed { index, sticker ->
            StickerLayerEditor(
                clipId = clip.id,
                clipDurationMs = clip.durationMs,
                sticker = sticker,
                selected = selectedLayerIndex == index,
                onSelect = {
                    resolveClipStickerLayerSelection(index, clip.allStickerOverlays.size)
                        ?.let(onSelectStickerLayer)
                },
                onDuplicate = { onDuplicateSticker(index) },
                canDuplicate = clip.allStickerOverlays.size < MAX_CLIP_STICKER_OVERLAYS,
                onMoveLayer = { direction -> onMoveStickerLayer(index, direction) },
                canMoveBackward = index > 0,
                canMoveForward = index < clip.allStickerOverlays.lastIndex,
                onRemove = { onRemoveSticker(index) },
                onResetAppearance = { onResetAppearance(index) },
                onResetFades = { onResetFades(index) },
                onScaleChange = { scale -> onScaleChange(index, scale) },
                onRotationChange = { degrees -> onRotationChange(index, degrees) },
                onOpacityChange = { opacity -> onOpacityChange(index, opacity) },
                onFadeInChange = { durationMs -> onFadeInChange(index, durationMs) },
                onFadeOutChange = { durationMs -> onFadeOutChange(index, durationMs) },
                onTimingChange = { startMs, endMs ->
                    onTimingChange(index, startMs, endMs)
                },
            )
        }
    }
}

@Composable
private fun StickerLayerEditor(
    clipId: String,
    clipDurationMs: Long,
    sticker: ClipStickerOverlay,
    selected: Boolean,
    onSelect: () -> Unit,
    onDuplicate: () -> Unit,
    canDuplicate: Boolean,
    onMoveLayer: (ClipStickerLayerMoveDirection) -> Unit,
    canMoveBackward: Boolean,
    canMoveForward: Boolean,
    onRemove: () -> Unit,
    onResetAppearance: () -> Unit,
    onResetFades: () -> Unit,
    onScaleChange: (Float) -> Unit,
    onRotationChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onFadeInChange: (Long) -> Unit,
    onFadeOutChange: (Long) -> Unit,
    onTimingChange: (Long?, Long?) -> Unit,
) {
    val safeDurationMs = clipDurationMs.coerceAtLeast(1L)
    val timingBounds = checkNotNull(
        calculateClipStickerTimingSliderBounds(
            clipDurationMs = safeDurationMs,
            requestedStartMs = sticker.startMs,
            requestedEndMs = sticker.endMs ?: safeDurationMs,
        ),
    )
    val safeStartMs = timingBounds.startMs
    val safeEndMs = timingBounds.endMs
    val durationSeconds = safeDurationMs / 1_000f
    val startSliderMaxSeconds = timingBounds.startSliderMaxMs / 1_000f
    val endSliderMinSeconds = timingBounds.endSliderMinMs / 1_000f
    // Avoid a collapsed Float range for extremely short or very long clips.
    val canAdjustStart = timingBounds.startSliderMaxMs > 0L &&
        startSliderMaxSeconds < durationSeconds
    val canAdjustEnd = timingBounds.endSliderMinMs < safeDurationMs &&
        endSliderMinSeconds > 0f && endSliderMinSeconds < durationSeconds
    val stickerAsset = ClipStickerAsset.fromId(sticker.assetId)
    var startSeconds by remember(clipId, sticker) {
        mutableFloatStateOf(safeStartMs / 1_000f)
    }
    var endSeconds by remember(clipId, sticker) {
        mutableFloatStateOf(safeEndMs / 1_000f)
    }
    var scaleDraft by remember(clipId, sticker) {
        mutableFloatStateOf(sticker.scale)
    }
    var rotationDraft by remember(clipId, sticker) {
        mutableFloatStateOf(sticker.rotationDegrees.toFloat())
    }
    var opacityDraft by remember(clipId, sticker) {
        mutableFloatStateOf(sticker.opacity)
    }
    var fadeInDraft by remember(clipId, sticker) {
        mutableFloatStateOf(sticker.fadeInMs / 1_000f)
    }
    var fadeOutDraft by remember(clipId, sticker) {
        mutableFloatStateOf(sticker.fadeOutMs / 1_000f)
    }
    var showFadeControls by remember(clipId) {
        mutableStateOf(false)
    }

    Column(
        Modifier.fillMaxWidth()
            .background(
                if (selected) VyroCutPalette.SurfaceSelected else VyroCutPalette.Background,
                RoundedCornerShape(VyroCutShapes.SmallCornerDp.dp),
            )
            .selectable(
                selected = selected,
                onClick = onSelect,
                role = Role.RadioButton,
            )
            .padding(
                horizontal = VyroCutSpacing.SmallDp.dp,
                vertical = VyroCutStickerPanelMetrics.LayerVerticalPaddingDp.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(VyroCutStickerPanelMetrics.LayerItemGapDp.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (stickerAsset != null) {
                Image(
                    painter = painterResource(id = stickerAsset.drawableResId),
                    contentDescription = stickerAsset.label,
                    modifier = Modifier.size(VyroCutStickerPanelMetrics.LayerAssetIconSizeDp.dp),
                )
                Text(
                    stickerAsset.label,
                    color = VyroCutPalette.TextPrimary,
                    fontSize = VyroCutTypography.CaptionSp.sp,
                )
            } else {
                Text(
                    sticker.symbol,
                    fontSize = VyroCutStickerPanelMetrics.LayerSymbolFontSizeSp.sp,
                )
            }
            Spacer(Modifier.width(VyroCutSpacing.SmallDp.dp))
            Text(
                sticker.position.name.lowercase().replace('_', ' '),
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.CaptionSp.sp,
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onDuplicate,
                enabled = canDuplicate,
                contentPadding = PaddingValues(
                    horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                    vertical = VyroCutSpacing.NoneDp.dp,
                ),
            ) {
                Text(
                    "Duplicate",
                    color = VyroCutPalette.TextPrimary,
                    fontSize = VyroCutTypography.CaptionSp.sp,
                )
            }
            if (selected) {
                TextButton(
                    onClick = {
                        scaleDraft = DEFAULT_CLIP_STICKER_SCALE
                        rotationDraft = DEFAULT_CLIP_STICKER_ROTATION_DEGREES.toFloat()
                        opacityDraft = DEFAULT_CLIP_STICKER_OPACITY
                        onResetAppearance()
                    },
                    enabled = !isClipStickerOverlayAppearanceDefault(sticker),
                    modifier = Modifier.semantics {
                        contentDescription = "Reset sticker size, rotation and opacity"
                    },
                    contentPadding = PaddingValues(
                        horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                        vertical = VyroCutSpacing.NoneDp.dp,
                    ),
                ) {
                    Text(
                        "Reset",
                        color = VyroCutPalette.TextPrimary,
                        fontSize = VyroCutTypography.CaptionSp.sp,
                    )
                }
            }
            TextButton(
                onClick = onRemove,
                contentPadding = PaddingValues(
                    horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                    vertical = VyroCutSpacing.NoneDp.dp,
                ),
            ) {
                Text(
                    "Remove",
                    color = VyroCutPalette.Danger,
                    fontSize = VyroCutTypography.CaptionSp.sp,
                )
            }
        }
        if (selected) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "LAYER ORDER",
                    color = VyroCutPalette.TextMuted,
                    fontSize = VyroCutTypography.ToolLabelSp.sp,
                    fontWeight = VyroCutTypography.StrongWeight,
                )
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { onMoveLayer(ClipStickerLayerMoveDirection.BACKWARD) },
                    enabled = canMoveBackward,
                    modifier = Modifier.semantics {
                        contentDescription = "Send sticker backward"
                    },
                    contentPadding = PaddingValues(
                        horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                        vertical = VyroCutSpacing.NoneDp.dp,
                    ),
                ) {
                    Text("Send back", fontSize = VyroCutTypography.CaptionSp.sp)
                }
                TextButton(
                    onClick = { onMoveLayer(ClipStickerLayerMoveDirection.FORWARD) },
                    enabled = canMoveForward,
                    modifier = Modifier.semantics {
                        contentDescription = "Bring sticker forward"
                    },
                    contentPadding = PaddingValues(
                        horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                        vertical = VyroCutSpacing.NoneDp.dp,
                    ),
                ) {
                    Text("Bring forward", fontSize = VyroCutTypography.CaptionSp.sp)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "SIZE ${String.format(Locale.US, "%.1f", scaleDraft)}×",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${MIN_CLIP_STICKER_SCALE}× – ${MAX_CLIP_STICKER_SCALE}×",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
        }
        Slider(
            value = scaleDraft.coerceIn(MIN_CLIP_STICKER_SCALE, MAX_CLIP_STICKER_SCALE),
            onValueChange = { scaleDraft = it },
            valueRange = MIN_CLIP_STICKER_SCALE..MAX_CLIP_STICKER_SCALE,
            steps = 14,
            onValueChangeFinished = { onScaleChange(scaleDraft) },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "ROTATION ${rotationDraft.toInt()}°",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${MIN_CLIP_STICKER_ROTATION_DEGREES}° – ${MAX_CLIP_STICKER_ROTATION_DEGREES}°",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
        }
        Slider(
            value = rotationDraft.coerceIn(
                MIN_CLIP_STICKER_ROTATION_DEGREES.toFloat(),
                MAX_CLIP_STICKER_ROTATION_DEGREES.toFloat(),
            ),
            onValueChange = { rotationDraft = it },
            valueRange = MIN_CLIP_STICKER_ROTATION_DEGREES.toFloat()..MAX_CLIP_STICKER_ROTATION_DEGREES.toFloat(),
            steps = 71,
            onValueChangeFinished = { onRotationChange(rotationDraft) },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "OPACITY ${String.format(Locale.US, "%.0f", opacityDraft * 100f)}%",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "0% – 100%",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
        }
        Slider(
            value = opacityDraft.coerceIn(MIN_CLIP_STICKER_OPACITY, MAX_CLIP_STICKER_OPACITY),
            onValueChange = { opacityDraft = it },
            valueRange = MIN_CLIP_STICKER_OPACITY..MAX_CLIP_STICKER_OPACITY,
            steps = 19,
            onValueChangeFinished = { onOpacityChange(opacityDraft) },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "FADE IN / OUT",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
                fontWeight = VyroCutTypography.StrongWeight,
            )
            Spacer(Modifier.weight(1f))
            if (selected && showFadeControls) {
                TextButton(
                    onClick = {
                        fadeInDraft = DEFAULT_CLIP_STICKER_FADE_DURATION_MS / 1_000f
                        fadeOutDraft = DEFAULT_CLIP_STICKER_FADE_DURATION_MS / 1_000f
                        onResetFades()
                    },
                    enabled = !isClipStickerOverlayFadeDefault(sticker),
                    modifier = Modifier.semantics {
                        contentDescription = "Reset sticker fade-in and fade-out"
                    },
                    contentPadding = PaddingValues(
                        horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                        vertical = VyroCutSpacing.NoneDp.dp,
                    ),
                ) {
                    Text(
                        "Reset",
                        color = VyroCutPalette.TextPrimary,
                        fontSize = VyroCutTypography.CaptionSp.sp,
                    )
                }
            }
            TextButton(
                onClick = { showFadeControls = !showFadeControls },
                contentPadding = PaddingValues(
                    horizontal = VyroCutStickerPanelMetrics.CompactActionButtonHorizontalPaddingDp.dp,
                    vertical = VyroCutSpacing.NoneDp.dp,
                ),
            ) {
                Text(
                    if (showFadeControls) "Hide" else "Adjust",
                    color = VyroCutPalette.TextPrimary,
                    fontSize = VyroCutTypography.CaptionSp.sp,
                )
            }
        }
        if (showFadeControls) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "IN ${String.format(Locale.US, "%.1f", fadeInDraft)}s",
                    color = VyroCutPalette.TextMuted,
                    fontSize = VyroCutTypography.ToolLabelSp.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "0.0s – ${String.format(Locale.US, "%.1f", MAX_CLIP_STICKER_FADE_DURATION_MS / 1_000f)}s",
                    color = VyroCutPalette.TextMuted,
                    fontSize = VyroCutTypography.ToolLabelSp.sp,
                )
            }
            Slider(
                value = fadeInDraft.coerceIn(0f, MAX_CLIP_STICKER_FADE_DURATION_MS / 1_000f),
                onValueChange = { fadeInDraft = it },
                valueRange = 0f..(MAX_CLIP_STICKER_FADE_DURATION_MS / 1_000f),
                steps = 29,
                onValueChangeFinished = { onFadeInChange((fadeInDraft * 1_000f).toLong()) },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "OUT ${String.format(Locale.US, "%.1f", fadeOutDraft)}s",
                    color = VyroCutPalette.TextMuted,
                    fontSize = VyroCutTypography.ToolLabelSp.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "0.0s – ${String.format(Locale.US, "%.1f", MAX_CLIP_STICKER_FADE_DURATION_MS / 1_000f)}s",
                    color = VyroCutPalette.TextMuted,
                    fontSize = VyroCutTypography.ToolLabelSp.sp,
                )
            }
            Slider(
                value = fadeOutDraft.coerceIn(0f, MAX_CLIP_STICKER_FADE_DURATION_MS / 1_000f),
                onValueChange = { fadeOutDraft = it },
                valueRange = 0f..(MAX_CLIP_STICKER_FADE_DURATION_MS / 1_000f),
                steps = 29,
                onValueChangeFinished = { onFadeOutChange((fadeOutDraft * 1_000f).toLong()) },
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "IN ${String.format(Locale.US, "%.1f", startSeconds)}s",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "OUT ${String.format(Locale.US, "%.1f", endSeconds)}s",
                color = VyroCutPalette.TextMuted,
                fontSize = VyroCutTypography.ToolLabelSp.sp,
            )
        }
        Slider(
            value = startSeconds.coerceIn(
                0f,
                if (canAdjustStart) startSliderMaxSeconds else durationSeconds,
            ),
            onValueChange = { startSeconds = it },
            valueRange = if (canAdjustStart) 0f..startSliderMaxSeconds else 0f..durationSeconds,
            enabled = canAdjustStart,
            onValueChangeFinished = {
                onTimingChange((startSeconds * 1_000f).toLong(), null)
            },
        )
        Slider(
            value = endSeconds.coerceIn(
                if (canAdjustEnd) endSliderMinSeconds else 0f,
                durationSeconds,
            ),
            onValueChange = { endSeconds = it },
            valueRange = if (canAdjustEnd) endSliderMinSeconds..durationSeconds else 0f..durationSeconds,
            enabled = canAdjustEnd,
            onValueChangeFinished = {
                onTimingChange(null, (endSeconds * 1_000f).toLong())
            },
        )
    }
}
