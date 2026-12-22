package com.mohamedrejeb.calf.sample.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.mohamedrejeb.calf.foldable.ExperimentalCalfFoldableApi
import com.mohamedrejeb.calf.foldable.FoldInfo
import com.mohamedrejeb.calf.foldable.FoldOrientation
import com.mohamedrejeb.calf.foldable.FoldPosture
import com.mohamedrejeb.calf.foldable.FoldSnapshot
import com.mohamedrejeb.calf.foldable.FoldState
import com.mohamedrejeb.calf.foldable.LocalFoldStateOverride
import com.mohamedrejeb.calf.sample.ui.theme.CalfTheme
import kotlin.test.Test
import kotlin.test.assertTrue

/** The Foldable demo's pane layout, driven by calf-foldable's fake state. One dp is one pixel. */
@OptIn(ExperimentalTestApi::class, ExperimentalCalfFoldableApi::class)
class FoldableScreenTest {

    private object Window : WindowInfo {
        override val isWindowFocused: Boolean = true
        override val containerSize: IntSize = IntSize(WIDTH, HEIGHT)
    }

    private fun foldAcross(posture: FoldPosture) = FoldState(
        FoldSnapshot(
            posture = posture,
            fold = FoldInfo(
                bounds = Rect(0f, FOLD_Y, WIDTH.toFloat(), FOLD_Y),
                orientation = FoldOrientation.Horizontal,
                isSeparating = posture == FoldPosture.HalfOpen,
            ),
        ),
    )

    @Test
    fun `half open with the fold across keeps the cover above the fold and the controls below`() =
        runComposeUiTest {
            setContent { Foldable(foldAcross(FoldPosture.HalfOpen)) }
            waitForIdle()

            onNodeWithText("Half open").assertIsDisplayed()
            val titleBottom = onNodeWithText("$PLAYER_ARTIST · $PLAYER_ALBUM").fetchSemanticsNode().boundsInRoot.bottom
            val controlsTop = onNodeWithContentDescription("Pause").fetchSemanticsNode().boundsInRoot.top
            assertTrue(titleBottom <= FOLD_Y, "the track ends at $titleBottom, below the fold")
            assertTrue(controlsTop >= FOLD_Y, "the controls start at $controlsTop, above the fold")
        }

    @Test
    fun `showing the layout swaps the tracks for the values below the fold`() = runComposeUiTest {
        setContent { Foldable(foldAcross(FoldPosture.HalfOpen)) }
        waitForIdle()
        onNodeWithText("Cover Story").assertExists()

        onNodeWithContentDescription("Show the layout").performClick()
        waitForIdle()

        onNodeWithText("Cover Story").assertDoesNotExist()
        val panesTop = onNodeWithText("Panes").fetchSemanticsNode().boundsInRoot.top
        assertTrue(panesTop >= FOLD_Y, "the values start at $panesTop, above the fold")
    }

    @Test
    fun `without a fold the player and its tracks share one pane`() = runComposeUiTest {
        setContent { Foldable(FoldState()) }
        waitForIdle()

        onNodeWithText("No fold").assertIsDisplayed()
        onNodeWithContentDescription("Pause").assertExists()
        onNodeWithText("Cover Story").assertExists()
    }

    @Composable
    private fun Foldable(state: FoldState) {
        CompositionLocalProvider(
            LocalWindowInfo provides Window,
            LocalDensity provides Density(1f),
            LocalFoldStateOverride provides state,
        ) {
            CalfTheme { FoldableScreen(navigateBack = {}) }
        }
    }

    private companion object {
        const val WIDTH = 800
        const val HEIGHT = 800
        const val FOLD_Y = HEIGHT / 2f
    }
}
