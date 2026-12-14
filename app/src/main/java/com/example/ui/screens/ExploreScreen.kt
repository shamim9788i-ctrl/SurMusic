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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Song
import com.example.ui.ExploreFilter
import com.example.ui.SurMusicUiState
import com.example.ui.components.SongListItemRow
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.DeepNightSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VoidPurple

@Composable
fun ExploreScreen(
  uiState: SurMusicUiState,
  filteredSongs: List<Song>,
  onQueryChange: (String) -> Unit,
  onSelectFilter: (ExploreFilter) -> Unit,
  onPlaySong: (Song, List<Song>) -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleOffline: (Song) -> Unit,
  onAddToPlaylist: (Song) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF13082B), DeepNightSurface, VoidPurple),
        ),
      ),
  ) {
    // Top title row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = stringResource(R.string.search_music),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
        Text(
          text = "${filteredSongs.size} Tracks • ${uiState.allSongs.size} Total Songs",
          color = NeonCyan,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
        )
      }
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = NeonCyan,
        modifier = Modifier.size(26.dp),
      )
    }

    // Search Bar matching screenshot
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .height(50.dp)
        .clip(RoundedCornerShape(25.dp))
        .background(CardPurpleSurface)
        .border(1.dp, GlassBorder, RoundedCornerShape(25.dp))
        .padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = SoftLavender,
        modifier = Modifier.size(20.dp),
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (uiState.searchQuery.isEmpty()) {
          Text(
            text = stringResource(R.string.search_placeholder),
            color = SoftLavender.copy(alpha = 0.7f),
            fontSize = 14.sp,
          )
        }
        BasicTextField(
          value = uiState.searchQuery,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
          cursorBrush = SolidColor(NeonCyan),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("search_input"),
        )
      }
      if (uiState.searchQuery.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.size(36.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Clear search",
            tint = SoftLavender,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Filter Chips Row
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(ExploreFilter.entries, key = { it.name }) { filter ->
        val selected = uiState.exploreFilter == filter
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) NeonPurple else CardPurpleSurface)
            .border(
              1.dp,
              if (selected) NeonPurple else GlassBorder,
              RoundedCornerShape(50),
            )
            .clickable { onSelectFilter(filter) }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("filter_chip_${filter.name.lowercase()}"),
        ) {
          Text(
            text = filter.label,
            color = if (selected) Color.White else SoftLavender,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (filteredSongs.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Rounded.MusicOff,
            contentDescription = null,
            tint = NeonPurple.copy(alpha = 0.7f),
            modifier = Modifier.size(56.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = stringResource(R.string.no_results_title),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.no_results_subtitle),
            color = SoftLavender,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filteredSongs, key = { it.id }) { song ->
          SongListItemRow(
            song = song,
            isCurrentSong = uiState.currentSong?.id == song.id,
            isPlaying = uiState.isPlaying,
            isLiked = uiState.likedSongIds.contains(song.id),
            isDownloaded = uiState.downloadedSongIds.contains(song.id),
            isDownloading = uiState.downloadingSongIds.contains(song.id),
            onPlayClick = { onPlaySong(song, filteredSongs) },
            onToggleLike = { onToggleLike(song.id) },
            onToggleOffline = { onToggleOffline(song) },
            onAddToPlaylist = { onAddToPlaylist(song) },
          )
        }
      }
    }
  }
}
