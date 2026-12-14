package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.example.data.model.ArtworkTheme
import com.example.data.model.Song
import com.example.ui.SurMusicUiState
import com.example.ui.components.NeonEqualizerWaveform
import com.example.ui.components.SongArtworkCard
import com.example.ui.components.SongDynamicBackground
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.ElevatedPurpleSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VividMagenta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
  uiState: SurMusicUiState,
  onBack: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleOffline: (Song) -> Unit,
  onOpenPlaylistPicker: (Song) -> Unit,
  onPlayQueueSong: (Song) -> Unit,
) {
  BackHandler(onBack = onBack)

  val song = uiState.currentSong ?: return
  val isLiked = uiState.likedSongIds.contains(song.id)
  val isDownloaded = uiState.downloadedSongIds.contains(song.id)
  val isDownloading = uiState.downloadingSongIds.contains(song.id)
  var showQueueSheet by remember { mutableStateOf(false) }
  var showTopMenu by remember { mutableStateOf(false) }

  val durationMs = uiState.durationMs.coerceAtLeast(1000L)
  val progress = (uiState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

  Box(modifier = Modifier.fillMaxSize()) {
    // Dynamic background illustration tailored to the playing song
    SongDynamicBackground(
      artworkTheme = song.artworkTheme,
      isPlaying = uiState.isPlaying,
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 22.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top navigation row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .size(48.dp)
            .testTag("now_playing_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = Color.White,
            modifier = Modifier.size(30.dp),
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "NOW PLAYING",
            color = SoftLavender,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
          )
          if (song.tagLabel.isNotBlank()) {
            Text(
              text = song.tagLabel,
              color = NeonCyan,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
            )
          }
        }

        Box {
          IconButton(
            onClick = { showTopMenu = true },
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = "More options",
              tint = Color.White,
            )
          }
          DropdownMenu(
            expanded = showTopMenu,
            onDismissRequest = { showTopMenu = false },
            containerColor = ElevatedPurpleSurface,
          ) {
            DropdownMenuItem(
              text = { Text("Add to Playlist", color = Color.White) },
              leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = NeonPurple) },
              onClick = {
                showTopMenu = false
                onOpenPlaylistPicker(song)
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
                showTopMenu = false
                onToggleOffline(song)
              },
            )
          }
        }
      }

      // Artwork Card sized adaptively for any phone or tablet
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f, fill = false),
        contentAlignment = Alignment.Center,
      ) {
        val cardSize = minOf(maxWidth * 0.84f, 290.dp)
        SongArtworkCard(
          artworkTheme = song.artworkTheme,
          modifier = Modifier
            .size(cardSize)
            .aspectRatio(1f),
          cornerRadius = 26.dp,
          showCenterIcon = true,
        )
      }

      // Song Title & Artist
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = song.title,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = song.artist,
          color = SoftLavender,
          fontSize = 16.sp,
          fontWeight = FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Seekbar + timestamps
      Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
          value = progress,
          onValueChange = { frac ->
            onSeekTo((frac * durationMs).toLong())
          },
          colors = SliderDefaults.colors(
            thumbColor = VividMagenta,
            activeTrackColor = NeonPurple,
            inactiveTrackColor = Color.White.copy(alpha = 0.22f),
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("now_playing_slider"),
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = formatDurationMs(uiState.positionMs),
            color = SoftLavender,
            fontSize = 12.sp,
          )
          Text(
            text = formatDurationMs(durationMs),
            color = SoftLavender,
            fontSize = 12.sp,
          )
        }
      }

      // Main Playback Controls
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 420.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onToggleShuffle,
          modifier = Modifier
            .size(48.dp)
            .testTag("shuffle_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shuffle,
            contentDescription = "Shuffle",
            tint = if (uiState.shuffleEnabled) NeonCyan else Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(24.dp),
          )
        }

        IconButton(
          onClick = onSkipPrevious,
          modifier = Modifier
            .size(52.dp)
            .testTag("previous_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipPrevious,
            contentDescription = "Previous",
            tint = Color.White,
            modifier = Modifier.size(34.dp),
          )
        }

        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(NeonPurple, VividMagenta)))
            .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
            .clickable(onClick = onTogglePlayPause)
            .testTag("now_playing_play_pause"),
          contentAlignment = Alignment.Center,
        ) {
          if (uiState.isBuffering) {
            CircularProgressIndicator(
              color = Color.White,
              modifier = Modifier.size(28.dp),
              strokeWidth = 3.dp,
            )
          } else {
            Icon(
              imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = if (uiState.isPlaying) "Pause" else "Play",
              tint = Color.White,
              modifier = Modifier.size(38.dp),
            )
          }
        }

        IconButton(
          onClick = onSkipNext,
          modifier = Modifier
            .size(52.dp)
            .testTag("next_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = "Next",
            tint = Color.White,
            modifier = Modifier.size(34.dp),
          )
        }

        IconButton(
          onClick = onCycleRepeat,
          modifier = Modifier
            .size(48.dp)
            .testTag("repeat_button"),
        ) {
          val repeatIcon = if (uiState.repeatMode == Player.REPEAT_MODE_ONE) {
            Icons.Rounded.RepeatOne
          } else {
            Icons.Rounded.Repeat
          }
          val repeatTint = if (uiState.repeatMode != Player.REPEAT_MODE_OFF) {
            NeonCyan
          } else {
            Color.White.copy(alpha = 0.72f)
          }
          Icon(
            imageVector = repeatIcon,
            contentDescription = "Repeat mode",
            tint = repeatTint,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      // Animated Neon Equalizer Waveform matching screenshot
      NeonEqualizerWaveform(
        isPlaying = uiState.isPlaying,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
        barCount = 34,
      )

      // Bottom Actions: Heart, Offline Download, Queue
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onToggleLike(song.id) },
          modifier = Modifier
            .size(48.dp)
            .testTag("now_playing_like"),
        ) {
          Icon(
            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isLiked) "Unlike" else "Like",
            tint = if (isLiked) NeonPurple else SoftLavender,
            modifier = Modifier.size(26.dp),
          )
        }

        IconButton(
          onClick = { onToggleOffline(song) },
          modifier = Modifier
            .size(48.dp)
            .testTag("now_playing_download"),
        ) {
          when {
            isDownloading -> CircularProgressIndicator(
              color = NeonCyan,
              modifier = Modifier.size(22.dp),
              strokeWidth = 2.5.dp,
            )
            isDownloaded -> Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Saved offline",
              tint = SuccessGreen,
              modifier = Modifier.size(26.dp),
            )
            else -> Icon(
              imageVector = Icons.Rounded.Download,
              contentDescription = "Save for offline",
              tint = SoftLavender,
              modifier = Modifier.size(26.dp),
            )
          }
        }

        IconButton(
          onClick = { showQueueSheet = true },
          modifier = Modifier
            .size(48.dp)
            .testTag("now_playing_queue"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
            contentDescription = "Up next queue",
            tint = SoftLavender,
            modifier = Modifier.size(28.dp),
          )
        }
      }
    }
  }

  if (showQueueSheet) {
    ModalBottomSheet(
      onDismissRequest = { showQueueSheet = false },
      containerColor = ElevatedPurpleSurface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
      ) {
        Text(
          text = "Up Next Queue",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          modifier = Modifier.padding(bottom = 12.dp),
        )
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.height(320.dp),
        ) {
          items(uiState.queue, key = { it.id }) { qSong ->
            val current = qSong.id == song.id
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (current) NeonPurple.copy(alpha = 0.28f) else CardPurpleSurface)
                .clickable {
                  onPlayQueueSong(qSong)
                  showQueueSheet = false
                }
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SongArtworkCard(
                artworkTheme = qSong.artworkTheme,
                modifier = Modifier.size(44.dp),
                cornerRadius = 10.dp,
              )
              Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                  text = qSong.title,
                  color = if (current) NeonCyan else Color.White,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = qSong.artist,
                  color = SoftLavender,
                  fontSize = 12.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}
