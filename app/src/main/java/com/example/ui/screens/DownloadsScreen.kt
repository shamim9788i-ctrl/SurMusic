package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowCircleDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DownloadedTrackInfo
import com.example.data.model.Song
import com.example.ui.SurMusicUiState
import com.example.ui.components.SongArtworkCard
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.DeepNightSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VoidPurple

@Composable
fun DownloadsScreen(
  uiState: SurMusicUiState,
  onPlayOfflineSong: (Song, List<Song>) -> Unit,
  onRemoveDownload: (Song) -> Unit,
  onClearAllDownloads: () -> Unit,
  onSaveFeaturedOffline: () -> Unit,
) {
  val tracks = uiState.downloadedTracks

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF13082B), DeepNightSurface, VoidPurple),
        ),
      ),
  ) {
    // Top Bar matching screenshot's Downloads screen
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.ArrowCircleDown,
          contentDescription = null,
          tint = NeonCyan,
          modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.downloads),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
      }

      if (tracks.isNotEmpty()) {
        IconButton(
          onClick = onClearAllDownloads,
          modifier = Modifier
            .size(48.dp)
            .testTag("clear_downloads_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Clear all downloads",
            tint = SoftLavender,
          )
        }
      }
    }

    if (tracks.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(84.dp)
              .clip(CircleShape)
              .background(CardPurpleSurface)
              .border(1.5.dp, NeonCyan.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.DownloadDone,
              contentDescription = null,
              tint = NeonCyan,
              modifier = Modifier.size(42.dp),
            )
          }
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = stringResource(R.string.no_downloads_title),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.no_downloads_subtitle),
            color = SoftLavender,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
          )
          Spacer(modifier = Modifier.height(22.dp))
          Button(
            onClick = onSaveFeaturedOffline,
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            shape = RoundedCornerShape(50),
            modifier = Modifier
              .height(48.dp)
              .testTag("save_featured_offline_button"),
          ) {
            Text("Save Avijog & Kesariya Offline", fontWeight = FontWeight.SemiBold)
          }
        }
      }
    } else {
      val offlineSongs = tracks.map { it.song }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(SuccessGreen.copy(alpha = 0.12f))
          .border(1.dp, SuccessGreen.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.OfflinePin,
          contentDescription = null,
          tint = SuccessGreen,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "${tracks.size} tracks saved • Ready for offline playback",
          color = Color.White,
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
        )
      }

      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(tracks, key = { it.song.id }) { info ->
          DownloadedTrackRow(
            info = info,
            isCurrentSong = uiState.currentSong?.id == info.song.id,
            onPlayClick = { onPlayOfflineSong(info.song, offlineSongs) },
            onRemoveClick = { onRemoveDownload(info.song) },
          )
        }
      }
    }
  }
}

@Composable
private fun DownloadedTrackRow(
  info: DownloadedTrackInfo,
  isCurrentSong: Boolean,
  onPlayClick: () -> Unit,
  onRemoveClick: () -> Unit,
) {
  val mbSize = (info.fileSizeBytes.toDouble() / (1024.0 * 1024.0)).coerceAtLeast(0.1)
  val sizeLabel = "%.1f MB".format(mbSize)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(CardPurpleSurface.copy(alpha = 0.72f))
      .border(
        1.dp,
        if (isCurrentSong) NeonCyan.copy(alpha = 0.65f) else GlassBorder,
        RoundedCornerShape(16.dp),
      )
      .clickable(onClick = onPlayClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SongArtworkCard(
      artworkTheme = info.song.artworkTheme,
      modifier = Modifier.size(56.dp),
      cornerRadius = 12.dp,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = info.song.title,
        style = MaterialTheme.typography.titleMedium,
        color = if (isCurrentSong) NeonCyan else Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = info.song.artist,
        color = SoftLavender,
        fontSize = 13.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = sizeLabel,
        color = SoftLavender.copy(alpha = 0.8f),
        fontSize = 12.sp,
      )
    }

    IconButton(
      onClick = onRemoveClick,
      modifier = Modifier.size(48.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.CheckCircle,
        contentDescription = "Saved offline, tap to remove",
        tint = SuccessGreen,
        modifier = Modifier.size(28.dp),
      )
    }
  }
}
