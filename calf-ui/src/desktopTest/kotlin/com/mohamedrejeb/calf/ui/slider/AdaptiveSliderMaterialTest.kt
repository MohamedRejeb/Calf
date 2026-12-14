package com.mohamedrejeb.calf.ui.slider

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The Material actual drives Material 3's slider through a `SliderState`: the slider still shows
 * the caller's value and reports changes to the caller, with the default thumb and a custom one.
 */
@OptIn(ExperimentalTestApi::class)
class AdaptiveSliderMaterialTest {
    @Test
    fun `a slider follows the value and reports changes`() = followsTheValue(customThumb = false)

    @Test
    fun `a slider with a custom thumb follows the value and reports changes`() = followsTheValue(customThumb = true)

    private fun followsTheValue(customThumb: Boolean) = runComposeUiTest {
        var value by mutableStateOf(0.2f)
        val changes = mutableListOf<Float>()
        setContent {
            AdaptiveSlider(
                value = value,
                onValueChange = { changes += it },
                modifier = Modifier.testTag(SLIDER).width(200.dp),
                thumb = if (customThumb) ({ Box(Modifier.size(20.dp)) }) else null,
            )
        }
        onNodeWithTag(SLIDER).assertRangeInfoEquals(ProgressBarRangeInfo(0.2f, 0f..1f))

        value = 0.8f
        waitForIdle()
        onNodeWithTag(SLIDER).assertRangeInfoEquals(ProgressBarRangeInfo(0.8f, 0f..1f))

        // The caller ignores the change, so the slider stays where the caller's value is.
        onNodeWithTag(SLIDER).performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
        waitForIdle()
        assertEquals(listOf(0.5f), changes)
        onNodeWithTag(SLIDER).assertRangeInfoEquals(ProgressBarRangeInfo(0.8f, 0f..1f))
    }

    private companion object {
        const val SLIDER = "slider"
    }
}
