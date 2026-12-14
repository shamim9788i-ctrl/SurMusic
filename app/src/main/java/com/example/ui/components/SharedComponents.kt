package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Song
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.ElevatedPurpleSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SuccessGreen

@Composable
fun SongListItemRow(
  song: Song,
  isCurrentSong: Boolean,
  isPlaying: Boolean,
  isLiked: Boolean,
  isDownloaded: Boolean,
  isDownloading: Boolean,
  onPlayClick: () -> Unit,
  onToggleLike: () -> Unit,
  onToggleOffline: () -> Unit,
  onAddToPlaylist: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(
        if (isCurrentSong) ElevatedPurpleSurface.copy(alpha = 0.85f)
        else CardPurpleSurface.copy(alpha = 0.58f),
      )
      .border(
        width = 1.dp,
        color = if (isCurrentSong) NeonPurple.copy(alpha = 0.6f) else GlassBorder,
        shape = RoundedCornerShape(16.dp),
      )
      .clickable(onClick = onPlayClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(contentAlignment = Alignment.Center) {
      SongArtworkCard(
        artworkTheme = song.artworkTheme,
        modifier = Modifier.size(54.dp),
        cornerRadius = 12.dp,
        showCenterIcon = !isCurrentSong,
      )
      if (isCurrentSong) {
        Icon(
          imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = null,
          tint = NeonCyan,
          modifier = Modifier.size(26.dp),
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = song.title,
        style = MaterialTheme.typography.titleMedium,
        color = if (isCurrentSong) NeonCyan else Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = song.artist,
          style = MaterialTheme.typography.bodyMedium,
          color = SoftLavender,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        if (isDownloaded) {
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Saved offline",
            tint = SuccessGreen,
            modifier = Modifier.size(14.dp),
          )
        }
      }
      val durationText = formatDurationMs(song.durationSeconds * 1000L)
      val metaLine = if (song.tagLabel.isNotBlank()) "${song.tagLabel} • $durationText" else durationText
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = metaLine,
        color = NeonCyan.copy(alpha = 0.85f),
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    if (isDownloading) {
      CircularProgressIndicator(
        modifier = Modifier
          .padding(horizontal = 8.dp)
          .size(20.dp),
        strokeWidth = 2.dp,
        color = NeonCyan,
      )
    } else {
      IconButton(
        onClick = onToggleLike,
        modifier = Modifier.size(44.dp),
      ) {
        Icon(
          imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = if (isLiked) "Unlike song" else "Like song",
          tint = if (isLiked) NeonPurple else SoftLavender,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    Box {
      IconButton(
        onClick = { menuExpanded = true },
        modifier = Modifier.size(44.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.MoreVert,
          contentDescription = "Song options",
          tint = SoftLavender,
        )
      }
      DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false },
        containerColor = ElevatedPurpleSurface,
      ) {
        DropdownMenuItem(
          text = { Text("Play Now", color = Color.White) },
          leadingIcon = { Icon(Icons.Rounded.PlayArrow, null, tint = NeonCyan) },
          onClick = {
            menuExpanded = false
            onPlayClick()
          },
        )
        DropdownMenuItem(
          text = {
            Text(
              if (isDownloaded) "Remove Offline Save" else "Save for Offline",
              color = Color.White,
            )
          },
          leadingIcon = {
            Icon(
              if (isDownloaded) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
              null,
              tint = if (isDownloaded) SuccessGreen else NeonCyan,
            )
          },
          onClick = {
            menuExpanded = false
            onToggleOffline()
          },
        )
        DropdownMenuItem(
          text = { Text("Add to Playlist", color = Color.White) },
          leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = NeonPurple) },
          onClick = {
            menuExpanded = false
            onAddToPlaylist()
          },
        )
      }
    }
  }
}

@Composable
fun MiniPlayerBar(
  song: Song,
  isPlaying: Boolean,
  positionMs: Long,
  durationMs: Long,
  onBarClick: () -> Unit,
  onPlayPauseClick: () -> Unit,
  onNextClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 6.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.horizontalGradient(
          listOf(
            Color(song.artworkTheme.primaryHex).copy(alpha = 0.92f),
            ElevatedPurpleSurface.copy(alpha = 0.96f),
          ),
        ),
      )
      .border(1.dp, NeonPurple.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
      .clickable(onClick = onBarClick)
      .testTag("mini_player_bar"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SongArtworkCard(
        artworkTheme = song.artworkTheme,
        modifier = Modifier.size(44.dp),
        cornerRadius = 10.dp,
        showCenterIcon = true,
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = song.title,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = song.artist,
          style = MaterialTheme.typography.bodyMedium,
          color = SoftLavender,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onPlayPauseClick,
          modifier = Modifier
            .size(48.dp)
            .testTag("mini_play_pause_button"),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(NeonPurple),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = if (isPlaying) "Pause" else "Play",
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        IconButton(
          onClick = onNextClick,
          modifier = Modifier
            .size(48.dp)
            .testTag("mini_next_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = "Next song",
            tint = Color.White,
          )
        }
      }
    }
    LinearProgressIndicator(
      progress = { progress },
      modifier = Modifier
        .fillMaxWidth()
        .height(2.5.dp),
      color = NeonCyan,
      trackColor = Color.White.copy(alpha = 0.14f),
    )
  }
}

fun formatDurationMs(ms: Long): String {
  val totalSec = (ms / 1000L).coerceAtLeast(0L)
  val min = totalSec / 60L
  val sec = totalSec % 60L
  return "%02d:%02d".format(min, sec)
}
