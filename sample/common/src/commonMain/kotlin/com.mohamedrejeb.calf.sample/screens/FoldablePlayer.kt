package com.mohamedrejeb.calf.sample.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

internal const val PLAYER_ALBUM = "Unfold"
internal const val PLAYER_ARTIST = "The Hinges"
private const val TICK_MILLIS = 250L
private const val RESTART_SECONDS = 3f

internal data class PlayerTrack(val title: String, val seconds: Int)

internal val PlayerTracks = listOf(
    PlayerTrack("Cover Story", seconds = 214),
    PlayerTrack("Two Sides", seconds = 187),
    PlayerTrack("Half Open", seconds = 243),
    PlayerTrack("Laptop Weather", seconds = 201),
    PlayerTrack("Mind the Crease", seconds = 176),
    PlayerTrack("Safe Area", seconds = 229),
    PlayerTrack("Tabletop", seconds = 194),
    PlayerTrack("Flat at Last", seconds = 258),
)

/** What the demo player is doing. There is no sound: only the position moves. */
@Stable
internal class PlayerState(trackIndex: Int = 1, position: Float = 64f, isPlaying: Boolean = true) {
    var trackIndex by mutableIntStateOf(trackIndex)
        private set

    /** Seconds into the track. */
    var position by mutableFloatStateOf(position)
        private set

    var isPlaying by mutableStateOf(isPlaying)

    val track: PlayerTrack
        get() = PlayerTracks[trackIndex]

    fun play(index: Int) {
        trackIndex = index.mod(PlayerTracks.size)
        position = 0f
        isPlaying = true
    }

    fun next() = play(trackIndex + 1)

    /** Back to the start of the track, or to the previous one when it has just started. */
    fun previous() = play(if (position > RESTART_SECONDS) trackIndex else trackIndex - 1)

    fun seekTo(seconds: Float) {
        position = seconds.coerceIn(0f, track.seconds.toFloat())
    }

    fun advance(seconds: Float) {
        if (position + seconds >= track.seconds) next() else position += seconds
    }

    companion object {
        val Saver = listSaver<PlayerState, Any>(
            save = { listOf(it.trackIndex, it.position, it.isPlaying) },
            restore = { PlayerState(it[0] as Int, it[1] as Float, it[2] as Boolean) },
        )
    }
}

@Composable
internal fun rememberPlayerState(): PlayerState {
    val player = rememberSaveable(saver = PlayerState.Saver) { PlayerState() }
    LaunchedEffect(player.isPlaying) {
        while (player.isPlaying) {
            delay(TICK_MILLIS)
            player.advance(TICK_MILLIS / 1000f)
        }
    }
    return player
}

/** "3:07" */
internal fun formatDuration(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
