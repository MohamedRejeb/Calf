package com.mohamedrejeb.calf.sample.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.calf.core.CalfIosOnlyApi
import com.mohamedrejeb.calf.foldable.ExperimentalCalfFoldableApi
import com.mohamedrejeb.calf.foldable.FoldState

private val OutlineStroke = 2.dp
private val PaneInset = 4.dp
private val PaneCorner = 22.dp
private val CoveredCorner = 12.dp
private val CoveredLabelMinWidth = 80.dp
private val LabelPaddingX = 10.dp
private val LabelPaddingY = 4.dp
private val BandLabelMargin = 16.dp
private const val FILL_ALPHA = 0.16f

/**
 * The layout, drawn over the player where it really is: the unsafe edges of the window, the safe
 * part of each pane, the fold with its margins, and on iPhone Duo what covers the display. The fold
 * and the covered areas come in the window's space and are moved by [screenOrigin].
 */
@OptIn(ExperimentalCalfFoldableApi::class, CalfIosOnlyApi::class)
@Composable
internal fun LayoutOverlay(
    foldState: FoldState,
    screenOrigin: Offset,
    safeInsets: EdgeInsets,
    paneBounds: List<Rect>,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelMedium.copy(color = Color.White)
    val edgeColor = MaterialTheme.colorScheme.outline
    val paneColor = MaterialTheme.colorScheme.primary
    val foldColor = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier.fillMaxSize()) {
        drawUnsafeEdges(safeInsets, edgeColor, textMeasurer, labelStyle)
        paneBounds.forEachIndexed { index, bounds ->
            val outline = bounds.deflate(PaneInset.toPx())
            drawOutline(outline, PaneCorner.toPx(), paneColor)
            val label = "Pane ${index + 1} · ${toDpInt(bounds.width)} × ${toDpInt(bounds.height)}"
            drawLabel(textMeasurer, label, outline.bottomCenter, paneColor, labelStyle)
        }

        val foldRegion = foldState.iosFoldRegion?.bounds ?: foldState.fold?.bounds
        foldRegion?.translate(-screenOrigin)?.let { drawFold(it, foldColor, textMeasurer, labelStyle) }

        foldState.iosOcclusionRegions.forEach { region ->
            val bounds = region.bounds.translate(-screenOrigin)
            drawRoundRect(foldColor.copy(alpha = FILL_ALPHA), bounds.topLeft, bounds.size, CornerRadius(CoveredCorner.toPx()))
            drawOutline(bounds, CoveredCorner.toPx(), foldColor)
            // The camera's area is smaller than the label, which would hide what is next to it.
            if (bounds.width >= CoveredLabelMinWidth.toPx()) {
                drawLabel(textMeasurer, "Covered", bounds.bottomCenter, foldColor, labelStyle)
            }
        }
    }
}

private fun DrawScope.drawUnsafeEdges(insets: EdgeInsets, color: Color, textMeasurer: TextMeasurer, style: TextStyle) {
    val fill = color.copy(alpha = FILL_ALPHA)
    val safeHeight = size.height - insets.top - insets.bottom
    drawRect(fill, Offset.Zero, Size(size.width, insets.top))
    drawRect(fill, Offset(0f, size.height - insets.bottom), Size(size.width, insets.bottom))
    drawRect(fill, Offset(0f, insets.top), Size(insets.left, safeHeight))
    drawRect(fill, Offset(size.width - insets.right, insets.top), Size(insets.right, safeHeight))

    // The top edge has no label: the clock is there.
    val sideCenterY = insets.top + safeHeight / 2f
    if (insets.left > 0f) drawBandLabel(textMeasurer, insets.left, Offset(insets.left / 2f, sideCenterY), color, style)
    if (insets.right > 0f) {
        drawBandLabel(textMeasurer, insets.right, Offset(size.width - insets.right / 2f, sideCenterY), color, style)
    }
    if (insets.bottom > 0f) {
        val center = Offset(BandLabelMargin.toPx() * 2, size.height - insets.bottom / 2f)
        drawBandLabel(textMeasurer, insets.bottom, center, color, style)
    }
}

/** "34 dp" in an edge, unless the edge is thinner than the label. */
private fun DrawScope.drawBandLabel(textMeasurer: TextMeasurer, thickness: Float, center: Offset, color: Color, style: TextStyle) {
    if (thickness >= BandLabelMargin.toPx() * 2) {
        drawLabel(textMeasurer, "${toDpInt(thickness)} dp", center, color, style)
    }
}

/** The margins around the fold shaded, and the fold itself as a line down (or across) the middle. */
private fun DrawScope.drawFold(bounds: Rect, color: Color, textMeasurer: TextMeasurer, style: TextStyle) {
    drawRect(color.copy(alpha = FILL_ALPHA), bounds.topLeft, bounds.size)
    if (bounds.height >= bounds.width) {
        drawLine(color, bounds.topCenter, bounds.bottomCenter, OutlineStroke.toPx())
    } else {
        drawLine(color, bounds.centerLeft, bounds.centerRight, OutlineStroke.toPx())
    }
    drawLabel(textMeasurer, "Fold", bounds.center, color, style)
}

private fun DrawScope.drawOutline(bounds: Rect, corner: Float, color: Color) {
    if (bounds.width <= 0f || bounds.height <= 0f) return
    drawRoundRect(color, bounds.topLeft, bounds.size, CornerRadius(corner), style = Stroke(OutlineStroke.toPx()))
}

private fun DrawScope.drawLabel(textMeasurer: TextMeasurer, text: String, center: Offset, color: Color, style: TextStyle) {
    val layout = textMeasurer.measure(text, style)
    val pill = Size(
        width = layout.size.width + LabelPaddingX.toPx() * 2,
        height = layout.size.height + LabelPaddingY.toPx() * 2,
    )
    // Where the window has no unsafe edge, a label on its border is moved inside.
    val topLeft = Offset(
        x = center.x - pill.width / 2f,
        y = (center.y - pill.height / 2f).coerceAtMost(size.height - pill.height),
    )
    drawRoundRect(color, topLeft, pill, CornerRadius(pill.height / 2f))
    drawText(layout, topLeft = topLeft + Offset(LabelPaddingX.toPx(), LabelPaddingY.toPx()))
}

private fun DrawScope.toDpInt(px: Float): Int = px.toDp().value.toInt()
