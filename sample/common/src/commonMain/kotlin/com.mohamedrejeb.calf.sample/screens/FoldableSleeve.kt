package com.mohamedrejeb.calf.sample.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.calf.foldable.ExperimentalCalfFoldableApi
import com.mohamedrejeb.calf.foldable.FoldOrientation
import com.mohamedrejeb.calf.sample.ui.theme.Indigo30
import com.mohamedrejeb.calf.sample.ui.theme.TileCoral
import com.mohamedrejeb.calf.sample.ui.theme.TileIndigo
import kotlin.math.PI
import kotlin.math.sin

private val SleeveCorner = 20.dp
private val SunTop = Color(0xFFFFD27A)
private val SunBottom = Color(0xFFFF6B7F)
private const val FLAT_DEGREES = 180f
private const val SLEEVE_CAMERA_DISTANCE = 20f
private const val SUN_RADIUS = 0.25f
private const val SUN_SHIFT = 0.16f
private const val MAX_SHADE = 0.55f

/** The near edges of a bent sleeve look larger; shrinking it keeps them inside its square. */
private const val BEND_SHRINK = 0.45f

/**
 * The album cover: a gatefold sleeve whose two panels follow the hinge. Flat, they line up into one
 * square and one sun; while the device bends, each panel tilts with its half of the screen and the
 * two halves of the sun slide apart.
 *
 * @param hingeDegrees read while drawing only, so a moving hinge never recomposes anything.
 * @param foldOrientation the direction of the crease, the same as the device's.
 */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
internal fun AlbumSleeve(
    hingeDegrees: () -> Float,
    foldOrientation: FoldOrientation,
    modifier: Modifier = Modifier,
) {
    val shadow = Shadow(radius = 28.dp, color = TileIndigo, offset = DpOffset(0.dp, 14.dp), alpha = 0.35f)
    val container = modifier
        .aspectRatio(1f)
        .graphicsLayer {
            val scale = 1f - BEND_SHRINK * bendOf(hingeDegrees())
            scaleX = scale
            scaleY = scale
        }
        .dropShadow(RoundedCornerShape(SleeveCorner), shadow)

    if (foldOrientation == FoldOrientation.Vertical) {
        Row(container) {
            SleevePanel(hingeDegrees, foldOrientation, isFirst = true, Modifier.weight(1f).fillMaxHeight())
            SleevePanel(hingeDegrees, foldOrientation, isFirst = false, Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        Column(container) {
            SleevePanel(hingeDegrees, foldOrientation, isFirst = true, Modifier.weight(1f).fillMaxWidth())
            SleevePanel(hingeDegrees, foldOrientation, isFirst = false, Modifier.weight(1f).fillMaxWidth())
        }
    }
}

/** Half of the sleeve, turning around the crease. It draws the whole cover, moved so its half shows. */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
private fun SleevePanel(
    hingeDegrees: () -> Float,
    foldOrientation: FoldOrientation,
    isFirst: Boolean,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val titleStyle = MaterialTheme.typography.titleLarge.copy(color = Color.White)
    val isVertical = foldOrientation == FoldOrientation.Vertical
    val side = if (isFirst) 1f else -1f

    Canvas(
        modifier.graphicsLayer {
            val tilt = side * (FLAT_DEGREES - hingeDegrees()) / 2f
            if (isVertical) rotationY = tilt else rotationX = -tilt
            val crease = if (isFirst) 1f else 0f
            transformOrigin = if (isVertical) TransformOrigin(crease, 0.5f) else TransformOrigin(0.5f, crease)
            cameraDistance = SLEEVE_CAMERA_DISTANCE
            shape = panelShape(isVertical, isFirst)
            clip = true
        },
    ) {
        val bend = bendOf(hingeDegrees())
        val cover = if (isVertical) Size(size.width * 2, size.height) else Size(size.width, size.height * 2)
        translate(
            left = if (isVertical && !isFirst) -size.width else 0f,
            top = if (!isVertical && !isFirst) -size.height else 0f,
        ) {
            val shift = -side * bend * SUN_SHIFT * cover.width
            drawCover(cover, sunOffset = if (isVertical) Offset(0f, shift) else Offset(shift, 0f))
            drawText(textMeasurer, PLAYER_ALBUM, Offset(18.dp.toPx(), 14.dp.toPx()), titleStyle)
            drawArtist(textMeasurer.measure(PLAYER_ARTIST, titleStyle.smaller()), cover)
        }
        // One panel turns away from the light, the other catches it.
        drawRect(if (isFirst) Color.Black else Color.White, alpha = bend * MAX_SHADE * if (isFirst) 1f else 0.5f)
    }
}

/** 0 lying flat, 1 shut. */
private fun bendOf(degrees: Float): Float = (FLAT_DEGREES - degrees) / FLAT_DEGREES

private fun panelShape(isVertical: Boolean, isFirst: Boolean): RoundedCornerShape =
    RoundedCornerShape(
        topStart = if (isFirst) SleeveCorner else 0.dp,
        topEnd = if (isFirst == !isVertical) SleeveCorner else 0.dp,
        bottomEnd = if (isFirst) 0.dp else SleeveCorner,
        bottomStart = if (isFirst == isVertical) SleeveCorner else 0.dp,
    )

private fun TextStyle.smaller(): TextStyle = copy(fontSize = fontSize * 0.6f, lineHeight = lineHeight * 0.6f)

private fun DrawScope.drawArtist(text: TextLayoutResult, cover: Size) {
    val margin = 18.dp.toPx()
    drawText(text, topLeft = Offset(cover.width - text.size.width - margin, cover.height - text.size.height - margin))
}

private fun DrawScope.drawCover(cover: Size, sunOffset: Offset) {
    val center = Offset(cover.width / 2f, cover.height / 2f) + sunOffset
    val radius = cover.width * SUN_RADIUS
    drawRect(
        brush = Brush.linearGradient(
            0f to Indigo30,
            0.55f to TileIndigo,
            1f to TileCoral,
            start = Offset.Zero,
            end = Offset(cover.width, cover.height),
        ),
        size = cover,
    )
    repeat(4) { ring ->
        drawCircle(
            color = Color.White.copy(alpha = 0.20f - ring * 0.04f),
            radius = radius * (1.28f + ring * 0.28f),
            center = center,
            style = Stroke(1.5.dp.toPx()),
        )
    }
    drawCircle(
        brush = Brush.verticalGradient(listOf(SunTop, SunBottom), center.y - radius, center.y + radius),
        radius = radius,
        center = center,
    )
}

/** Bars that dance while [isPlaying] and settle when it is not. Decorative. */
@Composable
internal fun EqualizerBars(
    isPlaying: Boolean,
    color: Color,
    barCount: Int,
    modifier: Modifier = Modifier,
) {
    val energy by animateFloatAsState(if (isPlaying) 1f else 0f)
    val phase by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 2_400, easing = LinearEasing)),
    )

    Canvas(modifier) {
        val slot = size.width / barCount
        val barWidth = slot * 0.55f
        // Settled bars do not read the phase, so a paused player stops redrawing.
        val turn = if (energy > 0f) phase else 0f
        repeat(barCount) { index ->
            // Whole numbers of turns per loop, so the animation repeats without a jump.
            val wave = sin(turn * (2 + index % 3) + index * 1.7f) * 0.5f + sin(turn * (1 + index % 2) + index * 0.6f) * 0.5f
            val level = 0.18f + energy * 0.82f * (0.5f + wave * 0.5f)
            val height = (size.height * level).coerceAtLeast(barWidth)
            drawRoundRect(
                color = color,
                topLeft = Offset(index * slot + (slot - barWidth) / 2f, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}
