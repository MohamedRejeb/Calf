package com.mohamedrejeb.calf.sample.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import com.mohamedrejeb.calf.foldable.ExperimentalCalfFoldableApi
import com.mohamedrejeb.calf.foldable.FoldOrientation
import com.mohamedrejeb.calf.foldable.FoldPanes
import com.mohamedrejeb.calf.foldable.rememberFoldState
import com.mohamedrejeb.calf.sample.components.DemoPage
import com.mohamedrejeb.calf.sample.ui.theme.Spacing
import kotlin.math.roundToInt

private const val BACKDROP_TINT = 0.7f
private const val SLEEVE_HEIGHT_FRACTION = 0.44f

/**
 * A music player that lives around the fold. The screen owns the whole window, edge to edge, and
 * lays the player out in the panes `calculatePanes` returns, each inset by its own share of the safe
 * area: the player and its tracks side by side in a book, the cover above the fold and the controls
 * below it in tabletop, one scrolling column on a single screen. The cover is a gatefold sleeve that
 * bends with the hinge.
 *
 * "Show the layout" draws the panes, the fold, the unsafe edges and (on iPhone Duo) the covered
 * areas over the player, and swaps the tracks for the values behind them. Everything here uses
 * calf-foldable's public API only.
 */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
fun FoldableScreen(navigateBack: () -> Unit) {
    val foldState = rememberFoldState()
    val windowSize = LocalWindowInfo.current.containerSize.toSize()
    val panes = foldState.calculatePanes(windowSize)
    val safeInsets = safeDrawingInsets()
    val player = rememberPlayerState()
    val sleeveDegrees = rememberSleeveDegrees(foldState)
    // The fold is reported in the window's space; the screen draws in its own. Null until placed,
    // so nothing is drawn at a wrong position on the first frame.
    var screenOrigin by remember { mutableStateOf<Offset?>(null) }
    var screenSize by remember { mutableStateOf(IntSize.Zero) }
    var showsLayout by rememberSaveable { mutableStateOf(false) }
    var showsDebugDump by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .playerBackdrop()
            .onPlaced {
                screenOrigin = restingOrigin(it.positionInRoot(), it.size.toSize(), windowSize)
                screenSize = it.size
            },
    ) {
        val origin = screenOrigin ?: return@Box
        if (screenSize == IntSize.Zero) return@Box
        val screen = Rect(Offset.Zero, screenSize.toSize())
        val bounds = paneSlots(panes, origin, screen, safeInsets)
            .mapIndexed { index, slot -> animatedPaneBounds(slot.safeBounds, index, panes, screenSize) }

        val header: @Composable () -> Unit = {
            FoldableHeader(foldState, showsLayout, onShowsLayoutChange = { showsLayout = it }, onClose = navigateBack)
        }
        val tracksOrDetails: @Composable () -> Unit = {
            Crossfade(showsLayout) { showsDetails ->
                if (showsDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sectionGap)) {
                        FoldableDetails(foldState, panes, screen, safeInsets, showsDebugDump) { showsDebugDump = it }
                    }
                } else {
                    TrackList(player)
                }
            }
        }

        when (panes.orientation) {
            null -> ScrollingPane(bounds.first(), screen.bottom) {
                header()
                // Leaves room for the controls on a short screen, such as the cover display.
                val sleeveHeight = with(LocalDensity.current) { (bounds.first().height * SLEEVE_HEIGHT_FRACTION).toDp() }
                NowPlaying(player, sleeveDegrees, sleeveModifier = Modifier.heightIn(max = sleeveHeight))
                tracksOrDetails()
            }

            FoldOrientation.Vertical -> {
                FixedPane(bounds.first()) {
                    header()
                    NowPlaying(player, sleeveDegrees, sleeveModifier = Modifier.weight(1f), Modifier.weight(1f))
                }
                ScrollingPane(bounds.last(), screen.bottom) { tracksOrDetails() }
            }

            FoldOrientation.Horizontal -> {
                FixedPane(bounds.first()) {
                    header()
                    TabletopStage(player, sleeveDegrees, Modifier.weight(1f))
                }
                ScrollingPane(bounds.last(), screen.bottom) {
                    PlayerControls(player, Modifier.align(Alignment.CenterHorizontally))
                    tracksOrDetails()
                }
            }
        }

        AnimatedVisibility(showsLayout, enter = fadeIn(), exit = fadeOut()) {
            LayoutOverlay(foldState, origin, safeInsets, bounds)
        }
    }
}

/** The two brand colours as a soft light, across both panes and under the unsafe edges. */
@Composable
private fun Modifier.playerBackdrop(): Modifier {
    val background = MaterialTheme.colorScheme.background
    val start = lerp(background, MaterialTheme.colorScheme.primaryContainer, BACKDROP_TINT)
    val end = lerp(background, MaterialTheme.colorScheme.tertiaryContainer, BACKDROP_TINT)
    return background(Brush.linearGradient(listOf(start, background, end)))
}

/**
 * Slides a pane when the room around the fold changes (the device bends or flattens), and places it
 * directly when the window or the split itself changes.
 */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
private fun animatedPaneBounds(target: Rect, index: Int, panes: FoldPanes, screenSize: IntSize): Rect =
    key(index, panes.orientation, screenSize) { animateRectAsState(target).value }

/** A page that fits its pane: its flexible part takes what the rest leaves. */
@Composable
private fun FixedPane(bounds: Rect, content: @Composable ColumnScope.() -> Unit) {
    PaneBox(bounds) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.l),
            modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.pageMargin, vertical = Spacing.l),
            content = content,
        )
    }
}

/** Scrolls under the home indicator, down to [screenBottom]; clipped, so nothing reaches the other unsafe edges. */
@Composable
private fun ScrollingPane(bounds: Rect, screenBottom: Float, content: @Composable ColumnScope.() -> Unit) {
    val bottomPadding = with(LocalDensity.current) { (screenBottom - bounds.bottom).coerceAtLeast(0f).toDp() }
    PaneBox(bounds.copy(bottom = screenBottom), Modifier.clipToBounds()) {
        DemoPage(
            contentPadding = PaddingValues(bottom = bottomPadding),
            containerColor = Color.Transparent,
            content = content,
        )
    }
}

/** Placed on the safe part of a pane. */
@Composable
private fun PaneBox(bounds: Rect, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (bounds.width <= 0f || bounds.height <= 0f) return
    with(LocalDensity.current) {
        Box(
            modifier = Modifier
                .offset { IntOffset(bounds.left.roundToInt(), bounds.top.roundToInt()) }
                .size(bounds.width.toDp(), bounds.height.toDp())
                .then(modifier),
        ) { content() }
    }
}

/** `WindowInsets.safeDrawing` in pixels, left and right as on screen. */
@Composable
private fun safeDrawingInsets(): EdgeInsets {
    val insets = WindowInsets.safeDrawing
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    return EdgeInsets(
        left = insets.getLeft(density, layoutDirection).toFloat(),
        top = insets.getTop(density).toFloat(),
        right = insets.getRight(density, layoutDirection).toFloat(),
        bottom = insets.getBottom(density).toFloat(),
    )
}
