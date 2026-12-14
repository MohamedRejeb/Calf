package com.mohamedrejeb.calf.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import com.mohamedrejeb.calf.core.InternalCalfApi

/**
 * Provides [locals], taken in another composition with `currentCompositionLocalContext`, to
 * [content], and follows them when they change.
 *
 * A provider that is given new values writes them into the states of the values it had. For
 * locals taken from another composition those states are not this provider's own: they belong to
 * the providers the caller was under. When the caller moves under other providers, as a
 * Navigation 3 entry does when it goes from one scene to another, an update in place writes the
 * new providers' values into the ones the caller left, for everything still below those. The
 * outgoing scene then got the incoming scene's set of entries to leave out, composed the entry a
 * second time, and Navigation 3 threw "Key … was used multiple times".
 *
 * So every new set of locals gets a provider of its own, and [content] moves into it with its
 * state. Two sets are the same as long as no value and no provider behind them changed.
 */
@InternalCalfApi
@Composable
public fun ForwardedCompositionLocals(
    locals: CompositionLocalContext,
    content: @Composable () -> Unit,
) {
    val movableContent = remember { movableContentOf<@Composable () -> Unit> { it() } }
    key(locals) {
        CompositionLocalProvider(locals) { movableContent(content) }
    }
}
