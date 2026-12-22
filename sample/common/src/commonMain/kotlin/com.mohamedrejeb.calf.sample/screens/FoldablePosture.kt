package com.mohamedrejeb.calf.sample.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.calf.core.CalfIosOnlyApi
import com.mohamedrejeb.calf.foldable.ExperimentalCalfFoldableApi
import com.mohamedrejeb.calf.foldable.FoldPosture
import com.mohamedrejeb.calf.foldable.FoldState
import com.mohamedrejeb.calf.sample.ui.theme.Spacing
import com.mohamedrejeb.calf.ui.button.AdaptiveIconButton
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val HingeGlyphSize = 22.dp
private val HingeGlyphStroke = 3.dp
private const val FLAT_DEGREES = 180f
private const val HALF_OPEN_DEGREES = 110f
private const val CLOSED_DEGREES = 8f

/** Close, the live posture, and the switch that draws the layout over the player. */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
internal fun FoldableHeader(
    foldState: FoldState,
    showsLayout: Boolean,
    onShowsLayoutChange: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        AdaptiveIconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
        }
        PosturePill(foldState)
        AdaptiveIconButton(onClick = { onShowsLayoutChange(!showsLayout) }) {
            Icon(
                imageVector = if (showsLayout) Icons.Filled.Layers else Icons.Outlined.Layers,
                contentDescription = if (showsLayout) "Hide the layout" else "Show the layout",
                tint = if (showsLayout) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

/**
 * The posture, with the hinge drawn from the side at its live angle. The angle follows the hinge
 * frame by frame, so only this pill recomposes with it.
 */
@OptIn(ExperimentalCalfFoldableApi::class, CalfIosOnlyApi::class)
@Composable
private fun PosturePill(foldState: FoldState, modifier: Modifier = Modifier) {
    val liveAngle by foldState.iosHingeAngle.collectAsState(initial = null)
    val angle = liveAngle ?: foldState.posture.nominalAngle()

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            modifier = Modifier.padding(start = Spacing.m, end = Spacing.l, top = Spacing.s, bottom = Spacing.s),
        ) {
            HingeGlyph(angle)
            Text(
                text = foldState.posture.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            liveAngle?.let {
                Text(
                    text = "${it.toInt()}°",
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Two panels meeting at a hinge, opened by [angle] degrees (0 shut, 180 flat). */
@Composable
private fun HingeGlyph(angle: Float, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier.size(HingeGlyphSize)) {
        val lift = (FLAT_DEGREES - angle) / 2f * PI.toFloat() / FLAT_DEGREES
        val length = size.width / 2f - HingeGlyphStroke.toPx() / 2f
        val rise = length * sin(lift)
        val hinge = Offset(size.width / 2f, size.height / 2f + rise / 2f)
        val reach = length * cos(lift)
        listOf(-reach, reach).forEach { x ->
            drawLine(color, hinge, hinge + Offset(x, -rise), HingeGlyphStroke.toPx(), StrokeCap.Round)
        }
    }
}

/**
 * How far the sleeve is opened, to be read while drawing: the live hinge angle on iPhone Duo, the
 * posture's usual angle where the platform gives no live one. On a single screen it lies flat.
 */
@OptIn(ExperimentalCalfFoldableApi::class, CalfIosOnlyApi::class)
@Composable
internal fun rememberSleeveDegrees(foldState: FoldState): () -> Float {
    val live = foldState.iosHingeAngle.collectAsState(initial = null)
    val usual = animateFloatAsState(foldState.posture.nominalAngle())
    return remember(foldState) {
        { if (foldState.posture.isOpen) live.value ?: usual.value else FLAT_DEGREES }
    }
}

@OptIn(ExperimentalCalfFoldableApi::class)
private val FoldPosture.label: String
    get() = when (this) {
        FoldPosture.NoFold -> "No fold"
        FoldPosture.Closed -> "Closed"
        FoldPosture.HalfOpen -> "Half open"
        FoldPosture.Flat -> "Flat"
    }

/** The angle drawn when the platform gives no live reading (Android, desktop, web). */
@OptIn(ExperimentalCalfFoldableApi::class)
private fun FoldPosture.nominalAngle(): Float =
    when (this) {
        FoldPosture.Closed -> CLOSED_DEGREES
        FoldPosture.HalfOpen -> HALF_OPEN_DEGREES
        FoldPosture.NoFold, FoldPosture.Flat -> FLAT_DEGREES
    }
