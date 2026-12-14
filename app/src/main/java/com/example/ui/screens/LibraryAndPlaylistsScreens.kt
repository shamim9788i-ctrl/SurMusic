package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SurMusicCatalog
import com.example.data.model.PlaylistUiModel
import com.example.data.model.Song
import com.example.ui.SurMusicUiState
import com.example.ui.components.SongArtworkCard
import com.example.ui.components.SongListItemRow
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.DeepNightSurface
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.ElevatedPurpleSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VoidPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
  uiState: SurMusicUiState,
  onOpenPlaylists: () -> Unit,
  onOpenArtists: () -> Unit,
  onImportLocalAudio: () -> Unit,
  onPlaySong: (Song, List<Song>) -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleOffline: (Song) -> Unit,
  onAddToPlaylist: (Song) -> Unit,
  onSetSleepTimer: (Int?) -> Unit,
) {
  val context = LocalContext.current
  var activeSubList by remember { mutableStateOf<String?>(null) } // "liked" | "recent" | null
  var showSettingsSheet by remember { mutableStateOf(false) }

  if (activeSubList != null) {
    BackHandler { activeSubList = null }
    val title = if (activeSubList == "liked") stringResource(R.string.liked_songs) else stringResource(R.string.recent_played)
    val songs = if (activeSubList == "liked") {
      uiState.allSongs.filter { uiState.likedSongIds.contains(it.id) }
    } else {
      uiState.recentSongs
    }
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF13082B), DeepNightSurface, VoidPurple))),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = { activeSubList = null }, modifier = Modifier.size(48.dp)) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = Color.White)
      }
      if (songs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text("No songs here yet. Tap any song to listen!", color = SoftLavender)
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(songs, key = { it.id }) { song ->
            SongListItemRow(
              song = song,
              isCurrentSong = uiState.currentSong?.id == song.id,
              isPlaying = uiState.isPlaying,
              isLiked = uiState.likedSongIds.contains(song.id),
              isDownloaded = uiState.downloadedSongIds.contains(song.id),
              isDownloading = uiState.downloadingSongIds.contains(song.id),
              onPlayClick = { onPlaySong(song, songs) },
              onToggleLike = { onToggleLike(song.id) },
              onToggleOffline = { onToggleOffline(song) },
              onAddToPlaylist = { onAddToPlaylist(song) },
            )
          }
        }
      }
    }
    return
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF13082B), DeepNightSurface, VoidPurple),
        ),
      ),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Person,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.my_library),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
      }
    }

    // Featured TikTok Creator Link Card (@shamim_1514) requested by user
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(Color(0xFF1E0B3B), Color(0xFF2B104E), Color(0xFF0A2A3B)),
            ),
          )
          .border(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(listOf(ElectricPink, NeonPurple, NeonCyan)),
            shape = RoundedCornerShape(18.dp),
          )
          .clickable {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SurMusicCatalog.TIKTOK_CREATOR_URL))
            runCatching { context.startActivity(intent) }
          }
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .testTag("tiktok_link_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(listOf(NeonCyan, ElectricPink))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.GraphicEq,
              contentDescription = "TikTok",
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.tiktok_profile_title),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
            Text(
              text = stringResource(R.string.tiktok_profile_subtitle),
              color = NeonCyan,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "Open TikTok profile",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    // Core Library rows matching screenshot
    item {
      Spacer(modifier = Modifier.height(8.dp))
      LibraryMenuRow(
        icon = Icons.Rounded.Favorite,
        iconTint = NeonPurple,
        title = stringResource(R.string.liked_songs),
        countLabel = "(${uiState.likedSongIds.size})",
        onClick = { activeSubList = "liked" },
        testTag = "library_liked_row",
      )
      LibraryMenuRow(
        icon = Icons.Rounded.History,
        iconTint = SoftLavender,
        title = stringResource(R.string.recent_played),
        countLabel = "(${uiState.recentSongs.size})",
        onClick = { activeSubList = "recent" },
        testTag = "library_recent_row",
      )
      LibraryMenuRow(
        icon = Icons.Rounded.Album,
        iconTint = Color.White,
        title = stringResource(R.string.albums_playlists),
        countLabel = "(${uiState.playlists.size})",
        onClick = onOpenPlaylists,
        testTag = "library_playlists_row",
      )
      LibraryMenuRow(
        icon = Icons.Rounded.Person,
        iconTint = Color.White,
        title = stringResource(R.string.artists),
        countLabel = "(${SurMusicCatalog.artists.size})",
        onClick = onOpenArtists,
        testTag = "library_artists_row",
      )
      LibraryMenuRow(
        icon = Icons.Rounded.AudioFile,
        iconTint = NeonCyan,
        title = stringResource(R.string.import_audio),
        countLabel = stringResource(R.string.import_audio_subtitle),
        onClick = onImportLocalAudio,
        testTag = "library_import_row",
      )
      LibraryMenuRow(
        icon = Icons.Rounded.Settings,
        iconTint = SoftLavender,
        title = stringResource(R.string.settings),
        countLabel = uiState.sleepTimerMinutesRemaining?.let { "Sleep Timer: ${it}m" } ?: "Background & Timer",
        onClick = { showSettingsSheet = true },
        testTag = "library_settings_row",
      )
    }
  }

  if (showSettingsSheet) {
    ModalBottomSheet(
      onDismissRequest = { showSettingsSheet = false },
      containerColor = ElevatedPurpleSurface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 8.dp),
      ) {
        Text(
          text = "SurMusic Settings",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardPurpleSurface)
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Check, null, tint = SuccessGreen)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(stringResource(R.string.background_play_active), color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("Media3 Foreground Service keeps music playing while using other apps", color = SoftLavender, fontSize = 12.sp)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Timer, null, tint = NeonCyan)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sleep Timer", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(null to "Off", 15 to "15m", 30 to "30m", 60 to "60m").forEach { (mins, label) ->
            val selected = uiState.sleepTimerMinutesRemaining == mins
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) NeonPurple else CardPurpleSurface)
                .border(1.dp, if (selected) NeonPurple else GlassBorder, RoundedCornerShape(50))
                .clickable {
                  onSetSleepTimer(mins)
                  showSettingsSheet = false
                }
                .padding(horizontal = 16.dp, vertical = 9.dp),
            ) {
              Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
          }
        }
        Spacer(modifier = Modifier.height(28.dp))
      }
    }
  }
}

@Composable
private fun LibraryMenuRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  countLabel: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Column {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 18.dp, vertical = 14.dp)
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(28.dp),
      )
      Spacer(modifier = Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
        )
        Text(
          text = countLabel,
          color = SoftLavender,
          fontSize = 12.sp,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = SoftLavender,
      )
    }
    HorizontalDivider(
      color = Color.White.copy(alpha = 0.06f),
      modifier = Modifier.padding(horizontal = 18.dp),
    )
  }
}

@Composable
fun PlaylistsScreen(
  uiState: SurMusicUiState,
  onBack: () -> Unit,
  onPlayPlaylist: (PlaylistUiModel) -> Unit,
  onCreatePlaylist: (String) -> Unit,
  onDeletePlaylist: (Long) -> Unit,
) {
  var showCreateDialog by remember { mutableStateOf(false) }
  var newPlaylistName by remember { mutableStateOf("") }

  BackHandler(onBack = onBack)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(Color(0xFF13082B), DeepNightSurface, VoidPurple))),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = NeonCyan)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.playlists),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
      }

      IconButton(
        onClick = { showCreateDialog = true },
        modifier = Modifier
          .size(48.dp)
          .testTag("create_playlist_button"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Create playlist", tint = Color.White)
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(uiState.playlists, key = { it.id }) { playlist ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardPurpleSurface.copy(alpha = 0.72f))
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable { onPlayPlaylist(playlist) }
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SongArtworkCard(
            artworkTheme = playlist.artworkTheme,
            modifier = Modifier.size(58.dp),
            cornerRadius = 14.dp,
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = playlist.name,
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${playlist.songIds.size} Songs",
              color = SoftLavender,
              fontSize = 13.sp,
            )
          }
          if (!playlist.isBuiltIn && playlist.id > 0L) {
            IconButton(
              onClick = { onDeletePlaylist(playlist.id) },
              modifier = Modifier.size(44.dp),
            ) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete playlist", tint = SoftLavender)
            }
          }
          IconButton(
            onClick = { onPlayPlaylist(playlist) },
            modifier = Modifier.size(44.dp),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play playlist", tint = NeonCyan)
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      containerColor = ElevatedPurpleSurface,
      title = { Text(stringResource(R.string.create_playlist), color = Color.White) },
      text = {
        OutlinedTextField(
          value = newPlaylistName,
          onValueChange = { newPlaylistName = it },
          placeholder = { Text(stringResource(R.string.playlist_name_hint), color = SoftLavender) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = GlassBorder,
          ),
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (newPlaylistName.isNotBlank()) {
              onCreatePlaylist(newPlaylistName)
              newPlaylistName = ""
              showCreateDialog = false
            }
          },
        ) {
          Text(stringResource(R.string.save), color = NeonCyan, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) {
          Text(stringResource(R.string.cancel), color = SoftLavender)
        }
      },
    )
  }
}
