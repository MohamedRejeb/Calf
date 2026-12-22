package com.mohamedrejeb.calf.sample.screens

import kotlin.test.Test
import kotlin.test.assertEquals

class PlayerStateTest {

    @Test
    fun theLastTrackIsFollowedByTheFirst() {
        val player = PlayerState(trackIndex = PlayerTracks.lastIndex, position = 0f)

        player.advance(PlayerTracks.last().seconds.toFloat())

        assertEquals(0, player.trackIndex)
        assertEquals(0f, player.position)
    }

    @Test
    fun previousRestartsATrackThatIsUnderWayThenGoesBack() {
        val player = PlayerState(trackIndex = 0, position = 30f)

        player.previous()
        assertEquals(0, player.trackIndex)

        player.previous()
        assertEquals(PlayerTracks.lastIndex, player.trackIndex)
    }

    @Test
    fun durationsArePaddedToTwoDigits() {
        assertEquals("3:07", formatDuration(187))
    }
}
