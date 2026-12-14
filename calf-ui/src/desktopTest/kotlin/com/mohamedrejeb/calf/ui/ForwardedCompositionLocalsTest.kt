package com.mohamedrejeb.calf.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.mohamedrejeb.calf.core.InternalCalfApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/**
 * Locals taken under one provider and forwarded elsewhere, then taken under another provider
 * while the first one is still composed: what an iOS sheet's content sees when the Navigation 3
 * entry that opened it moves from the outgoing scene to the incoming one.
 */
@OptIn(ExperimentalTestApi::class, InternalCalfApi::class)
class ForwardedCompositionLocalsTest {
    private var callerIsUnderSecond by mutableStateOf(false)
    private var seenUnderFirst = ""
    private var seenByForwarded = ""
    private var stateOfForwarded: Any? = null

    /** Two providers that both stay composed, and [forward] with the locals of the one the caller is under. */
    @Composable
    private fun TwoProviders(forward: @Composable (CompositionLocalContext, @Composable () -> Unit) -> Unit) {
        lateinit var first: State<CompositionLocalContext>
        lateinit var second: State<CompositionLocalContext>
        CompositionLocalProvider(LocalLabel provides "first") {
            first = rememberUpdatedState(currentCompositionLocalContext)
            ReadLabel { seenUnderFirst = it }
        }
        CompositionLocalProvider(LocalLabel provides "second") {
            second = rememberUpdatedState(currentCompositionLocalContext)
        }
        forward(if (callerIsUnderSecond) second.value else first.value) {
            ReadLabel { seenByForwarded = it }
            stateOfForwarded = remember { Any() }
        }
    }

    @Composable
    private fun ReadLabel(onLabel: (String) -> Unit) = onLabel(LocalLabel.current)

    @Test
    fun `the forwarded locals follow the caller and leave the provider it left alone`() = runComposeUiTest {
        setContent { TwoProviders { locals, content -> ForwardedCompositionLocals(locals, content) } }
        waitForIdle()
        assertEquals("first", seenByForwarded)
        val stateBefore = stateOfForwarded

        callerIsUnderSecond = true
        waitForIdle()

        assertEquals("second", seenByForwarded)
        assertEquals("first", seenUnderFirst)
        assertSame(stateBefore, stateOfForwarded, "the content was composed again instead of moved")
    }

    @Test
    fun `a provider updated in place writes the new locals into the provider that was left`() = runComposeUiTest {
        setContent { TwoProviders { locals, content -> CompositionLocalProvider(locals, content) } }
        waitForIdle()

        callerIsUnderSecond = true
        waitForIdle()

        assertEquals(
            "second",
            seenUnderFirst,
            "Compose no longer writes forwarded locals into the provider they came from; ForwardedCompositionLocals can go",
        )
    }
}

private val LocalLabel = compositionLocalOf { "none" }
