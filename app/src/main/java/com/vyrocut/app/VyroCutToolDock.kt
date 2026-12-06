package com.vyrocut.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

private data class EditorTool(val title: String, val icon: ImageVector)

@Composable
internal fun VyroCutToolDock(
    activeTool: String,
    onToolSelected: (String) -> Unit,
) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val metrics = toolDockLayoutMetrics(
            availableWidthDp = maxWidth.value,
            fontScale = LocalDensity.current.fontScale,
        )
        val tools = listOf(
            EditorTool("Edit", Icons.Default.ContentCut),
            EditorTool("Audio", Icons.Default.AudioFile),
            EditorTool("Text", Icons.Default.TextFields),
            EditorTool("Stickers", Icons.Default.EmojiEmotions),
            EditorTool("Effects", Icons.Default.AutoAwesome),
            EditorTool("Filters", Icons.Default.FilterVintage),
            EditorTool("Ratio", Icons.Default.AspectRatio),
            EditorTool("Canvas", Icons.Default.Palette),
            EditorTool("Adjust", Icons.Default.Tune),
            EditorTool("Export", Icons.Default.Save),
        )
        val density = LocalDensity.current
        LaunchedEffect(activeTool, metrics, maxWidth) {
            val selectedIndex = tools.indexOfFirst { it.title == activeTool }
            if (selectedIndex >= 0) {
                val viewportWidthPx = with(density) { maxWidth.toPx().roundToInt() }
                    .coerceAtLeast(0)
                val itemWidthDp = metrics.buttonWidthDp +
                    2 * metrics.itemHorizontalPaddingDp
                val itemWidthPx = with(density) { itemWidthDp.dp.toPx().roundToInt() }
                    .coerceAtLeast(0)
                val itemGapPx = with(density) {
                    VyroCutControlMetrics.ToolDockItemGapDp.dp.toPx().roundToInt()
                }.coerceAtLeast(0)
                val leadingPaddingPx = with(density) {
                    VyroCutControlMetrics.ToolDockHorizontalPaddingDp.dp.toPx().roundToInt()
                }.coerceAtLeast(0)
                val itemStartPx = (
                    leadingPaddingPx.toLong() +
                        selectedIndex.toLong() * (itemWidthPx.toLong() + itemGapPx)
                    ).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                val targetScrollPx = toolDockSelectedItemScrollTargetPx(
                    currentScrollPx = scrollState.value,
                    viewportWidthPx = viewportWidthPx,
                    itemStartPx = itemStartPx,
                    itemWidthPx = itemWidthPx,
                    edgeInsetPx = with(density) {
                        VyroCutControlMetrics.ToolDockSelectedItemEdgeInsetDp.dp.toPx().roundToInt()
                    }.coerceAtLeast(0),
                )
                if (targetScrollPx > scrollState.value && scrollState.maxValue == 0) {
                    val maxScrollPx = snapshotFlow { scrollState.maxValue }
                        .first { it > 0 }
                    scrollState.animateScrollTo(targetScrollPx.coerceAtMost(maxScrollPx))
                } else if (targetScrollPx != scrollState.value) {
                    scrollState.animateScrollTo(targetScrollPx)
                }
            }
        }
        Row(
            Modifier.background(
                VyroCutPalette.SurfaceToolbar,
                RoundedCornerShape(VyroCutShapes.MediumCornerDp.dp),
            )
                .horizontalScroll(scrollState)
                .padding(
                    horizontal = VyroCutControlMetrics.ToolDockHorizontalPaddingDp.dp,
                    vertical = VyroCutControlMetrics.ToolDockVerticalPaddingDp.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(VyroCutControlMetrics.ToolDockItemGapDp.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tools.forEach { tool ->
                val isSelected = activeTool == tool.title
                Column(
                    modifier = Modifier
                        .background(
                            toolDockItemBackground(isSelected),
                            RoundedCornerShape(VyroCutShapes.ToolItemCornerDp.dp),
                        )
                        .padding(
                            horizontal = metrics.itemHorizontalPaddingDp.dp,
                            vertical = VyroCutControlMetrics.ToolDockItemVerticalPaddingDp.dp,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TextButton(
                        onClick = { onToolSelected(tool.title) },
                        modifier = Modifier
                            .size(
                                width = metrics.buttonWidthDp.dp,
                                height = metrics.buttonHeightDp.dp,
                            )
                            .semantics { this.selected = isSelected },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(VyroCutSpacing.NoneDp.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                tool.icon,
                                contentDescription = null,
                                tint = toolDockIconTint(isSelected),
                                modifier = Modifier.size(metrics.iconSizeDp.dp),
                            )
                            Spacer(Modifier.height(VyroCutControlMetrics.ToolDockIconLabelGapDp.dp))
                            Text(
                                tool.title,
                                style = if (isSelected) {
                                    VyroCutToolDockTypography.SelectedLabelStyle
                                } else {
                                    VyroCutToolDockTypography.LabelStyle
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(VyroCutSpacing.XXSmallDp.dp))
                    Spacer(
                        Modifier.size(
                            width = VyroCutControlMetrics.ToolIndicatorWidthDp.dp,
                            height = VyroCutControlMetrics.ToolIndicatorHeightDp.dp,
                        )
                            .background(
                                toolDockIndicatorTint(isSelected),
                                RoundedCornerShape(VyroCutControlMetrics.ToolIndicatorCornerDp.dp),
                            ),
                    )
                }
            }
        }
    }
}
