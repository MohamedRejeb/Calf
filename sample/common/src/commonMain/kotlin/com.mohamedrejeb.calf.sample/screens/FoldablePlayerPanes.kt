package com.mohamedrejeb.calf.sample.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.calf.foldable.ExperimentalCalfFoldableApi
import com.mohamedrejeb.calf.foldable.FoldOrientation
import com.mohamedrejeb.calf.sample.components.DemoDivider
import com.mohamedrejeb.calf.sample.components.DemoListCard
import com.mohamedrejeb.calf.sample.components.DemoRow
import com.mohamedrejeb.calf.sample.ui.theme.Spacing
import com.mohamedrejeb.calf.ui.button.AdaptiveIconButton
import com.mohamedrejeb.calf.ui.button.LiquidGlassButtonColors
import com.mohamedrejeb.calf.ui.slider.AdaptiveSlider

private val SleeveMaxSize = 320.dp
private val ControlsMaxWidth = 420.dp
private val PlayButtonSize = 72.dp
private val SkipButtonSize = 56.dp
private val TrackMarkWidth = 24.dp

/** The cover, the track and the controls: one side of a book, or the top of a single screen. */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
internal fun NowPlaying(player: PlayerState, sleeveDegrees: () -> Float, sleeveModifier: Modifier, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.l),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = sleeveModifier.fillMaxWidth()) {
            AlbumSleeve(
                hingeDegrees = sleeveDegrees,
                foldOrientation = FoldOrientation.Vertical,
                modifier = Modifier.sizeIn(maxWidth = SleeveMaxSize, maxHeight = SleeveMaxSize),
            )
        }
        TrackTitle(player, textAlign = TextAlign.Center)
        PlayerControls(player)
    }
}

/** Tabletop, above the fold: the cover and the track, large enough to watch from a distance. */
@OptIn(ExperimentalCalfFoldableApi::class)
@Composable
internal fun TabletopStage(player: PlayerState, sleeveDegrees: () -> Float, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxHeight()) {
            AlbumSleeve(
                hingeDegrees = sleeveDegrees,
                foldOrientation = FoldOrientation.Horizontal,
                modifier = Modifier.sizeIn(maxWidth = SleeveMaxSize, maxHeight = SleeveMaxSize),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.l), modifier = Modifier.weight(1f)) {
            TrackTitle(player, textAlign = TextAlign.Start)
            EqualizerBars(
                isPlaying = player.isPlaying,
                color = MaterialTheme.colorScheme.primary,
                barCount = 18,
                modifier = Modifier.fillMaxWidth().height(64.dp),
            )
        }
    }
}

@Composable
private fun TrackTitle(player: PlayerState, textAlign: TextAlign) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            text = player.track.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "$PLAYER_ARTIST · $PLAYER_ALBUM",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** The position and the transport buttons. In tabletop they are what lies flat, below the fold. */
@Composable
internal fun PlayerControls(player: PlayerState, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.sizeIn(maxWidth = ControlsMaxWidth).fillMaxWidth(),
    ) {
        PlayerPosition(player)
        Spacer(Modifier.height(Spacing.s))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            SkipButton(onClick = player::previous) { Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track") }
            PlayButton(isPlaying = player.isPlaying, onClick = { player.isPlaying = !player.isPlaying })
            SkipButton(onClick = player::next) { Icon(Icons.Filled.SkipNext, contentDescription = "Next track") }
        }
    }
}

/** On its own so that only this recomposes as the track plays. */
@Composable
private fun PlayerPosition(player: PlayerState) {
    AdaptiveSlider(
        value = player.position,
        onValueChange = player::seekTo,
        valueRange = 0f..player.track.seconds.toFloat(),
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        TimeLabel(formatDuration(player.position.toInt()))
        TimeLabel("-" + formatDuration(player.track.seconds - player.position.toInt()))
    }
}

@Composable
private fun TimeLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun PlayButton(isPlaying: Boolean, onClick: () -> Unit) {
    val container = MaterialTheme.colorScheme.primary
    val content = MaterialTheme.colorScheme.onPrimary
    AdaptiveIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = container, contentColor = content),
        liquidGlassColors = LiquidGlassButtonColors(
            tintColor = container,
            surfaceColor = Color.Unspecified,
            contentColor = content,
            disabledContentColor = content,
        ),
        modifier = Modifier.size(PlayButtonSize),
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = content,
            modifier = Modifier.size(36.dp),
        )
    }
}

@Composable
private fun SkipButton(onClick: () -> Unit, icon: @Composable () -> Unit) {
    AdaptiveIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
        modifier = Modifier.size(SkipButtonSize),
        content = icon,
    )
}

/** The album's tracks: the other side of a book, or below the controls. */
@Composable
internal fun TrackList(player: PlayerState, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = PLAYER_ALBUM,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = Spacing.xs),
        )
        FinePrint("${PlayerTracks.size} songs · ${PlayerTracks.sumOf { it.seconds } / 60} min")
        Spacer(Modifier.height(Spacing.m))
        DemoListCard {
            PlayerTracks.forEachIndexed { index, track ->
                if (index > 0) DemoDivider(startIndent = Spacing.l + TrackMarkWidth + Spacing.m)
                DemoRow(
                    title = track.title,
                    selected = index == player.trackIndex,
                    leading = { TrackMark(number = index + 1, isCurrent = index == player.trackIndex, isPlaying = player.isPlaying) },
                    trailing = { TimeLabel(formatDuration(track.seconds)) },
                    onClick = { player.play(index) },
                )
            }
        }
        Spacer(Modifier.height(Spacing.m))
        FinePrint("A demo player without sound. Fold the device: the panes follow, and so does the cover.")
    }
}

@Composable
private fun FinePrint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = Spacing.xs),
    )
}

@Composable
private fun TrackMark(number: Int, isCurrent: Boolean, isPlaying: Boolean) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.width(TrackMarkWidth)) {
        if (isCurrent) {
            EqualizerBars(isPlaying, MaterialTheme.colorScheme.primary, barCount = 4, Modifier.size(18.dp, 16.dp))
        } else {
            TimeLabel(number.toString())
        }
    }
}
