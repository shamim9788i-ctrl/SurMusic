package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SurMusicCatalog
import com.example.data.model.ArtistProfile
import com.example.data.model.ArtworkTheme
import com.example.data.model.Song
import com.example.data.model.TrendingMix
import com.example.ui.SurMusicUiState
import com.example.ui.components.SongArtworkCard
import com.example.ui.components.SongListItemRow
import com.example.ui.components.SurMusicBrandWordmark
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.DeepNightSurface
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.VoidPurple

@Composable
fun HomeScreen(
  uiState: SurMusicUiState,
  onOpenMenu: () -> Unit,
  onOpenSearch: () -> Unit,
  onPlayHeroMix: () -> Unit,
  onPlayMix: (TrendingMix) -> Unit,
  onSelectArtist: (ArtistProfile) -> Unit,
  onSeeAllTrending: () -> Unit,
  onSeeAllArtists: () -> Unit,
  onPlaySong: (Song) -> Unit,
  onToggleLike: (String) -> Unit,
  onToggleOffline: (Song) -> Unit,
  onAddToPlaylist: (Song) -> Unit,
) {
  val viralSongs = uiState.allSongs.filter { it.isTrending || it.isTikTokViral }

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
    // Top Header matching screenshot
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onOpenMenu,
          modifier = Modifier
            .size(48.dp)
            .testTag("home_menu_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Menu,
            contentDescription = "Open menu",
            tint = Color.White,
          )
        }

        SurMusicBrandWordmark(fontSize = 23.sp, italic = true)

        IconButton(
          onClick = onOpenSearch,
          modifier = Modifier
            .size(48.dp)
            .testTag("home_search_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search music",
            tint = Color.White,
          )
        }
      }
    }

    // Hero Banner: "Music Makes Life Better"
    item {
      HeroBannerCard(
        onPlayClick = onPlayHeroMix,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )
    }

    // Section: Trending Now
    item {
      SectionHeader(
        title = stringResource(R.string.trending_now),
        onSeeAll = onSeeAllTrending,
        modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 18.dp, bottom = 10.dp),
      )
    }

    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(SurMusicCatalog.trendingMixes, key = { it.id }) { mix ->
          TrendingMixCard(
            mix = mix,
            onClick = { onPlayMix(mix) },
          )
        }
      }
    }

    // Section: Popular Artists
    item {
      SectionHeader(
        title = stringResource(R.string.popular_artists),
        onSeeAll = onSeeAllArtists,
        modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 22.dp, bottom = 12.dp),
      )
    }

    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        items(SurMusicCatalog.artists, key = { it.id }) { artist ->
          ArtistAvatarCard(
            artist = artist,
            onClick = { onSelectArtist(artist) },
          )
        }
      }
    }

    // Section: Viral Bangla & Hindi Tracks
    item {
      SectionHeader(
        title = "Bangla & Hindi Viral",
        onSeeAll = onSeeAllTrending,
        modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 22.dp, bottom = 10.dp),
      )
    }

    items(viralSongs.take(8), key = { it.id }) { song ->
      SongListItemRow(
        song = song,
        isCurrentSong = uiState.currentSong?.id == song.id,
        isPlaying = uiState.isPlaying,
        isLiked = uiState.likedSongIds.contains(song.id),
        isDownloaded = uiState.downloadedSongIds.contains(song.id),
        isDownloading = uiState.downloadingSongIds.contains(song.id),
        onPlayClick = { onPlaySong(song) },
        onToggleLike = { onToggleLike(song.id) },
        onToggleOffline = { onToggleOffline(song) },
        onAddToPlaylist = { onAddToPlaylist(song) },
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
      )
    }
  }
}

@Composable
private fun HeroBannerCard(
  onPlayClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(172.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(
            Color(0xFF4C1D95),
            Color(0xFF9333EA),
            Color(0xFFEC4899),
            Color(0xFF06B6D4),
          ),
        ),
      )
      .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(22.dp))
      .clickable(onClick = onPlayClick)
      .testTag("hero_banner_card"),
  ) {
    // Sunset silhouette & headphones illustration via Canvas
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Glowing sunset orb
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xFFFDE047).copy(alpha = 0.65f), Color(0xFFEC4899).copy(alpha = 0.35f), Color.Transparent),
          center = Offset(w * 0.72f, h * 0.42f),
          radius = h * 0.72f,
        ),
        radius = h * 0.72f,
        center = Offset(w * 0.72f, h * 0.42f),
      )

      // Dark horizon mountain & listener silhouette
      val silhouette = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.78f)
        quadraticTo(w * 0.28f, h * 0.64f, w * 0.56f, h * 0.78f)
        quadraticTo(w * 0.80f, h * 0.88f, w, h * 0.72f)
        lineTo(w, h)
        close()
      }
      drawPath(silhouette, color = VoidPurple.copy(alpha = 0.75f))

      // Subtle dark left scrim for crisp text readability
      drawRect(
        brush = Brush.horizontalGradient(
          colors = listOf(VoidPurple.copy(alpha = 0.78f), Color.Transparent),
          startX = 0f,
          endX = w * 0.65f,
        ),
      )
    }

    Column(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .padding(start = 20.dp, end = 88.dp),
    ) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(VoidPurple.copy(alpha = 0.55f))
          .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(50))
          .padding(horizontal = 10.dp, vertical = 4.dp),
      ) {
        Text(
          text = "Background Play • Bangla & Hindi",
          color = NeonCyan,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.hero_title),
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        lineHeight = 29.sp,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "1,000+ Tanvir Evan, Arijit Singh & Viral Songs",
        color = Color.White.copy(alpha = 0.86f),
        fontSize = 12.sp,
      )
    }

    // Glowing headphone badge top-right
    Icon(
      imageVector = Icons.Rounded.Headphones,
      contentDescription = null,
      tint = Color.White.copy(alpha = 0.28f),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(18.dp)
        .size(64.dp),
    )

    // Purple circular play button bottom-right (matching screenshot)
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .size(48.dp)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(listOf(NeonPurple, VividMagenta)),
        )
        .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        .clickable(onClick = onPlayClick)
        .testTag("hero_play_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.PlayArrow,
        contentDescription = "Play featured mix",
        tint = Color.White,
        modifier = Modifier.size(28.dp),
      )
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  onSeeAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = Color.White,
    )
    Row(
      modifier = Modifier
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onSeeAll)
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.see_all),
        color = SoftLavender,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
      )
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = SoftLavender,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun TrendingMixCard(
  mix: TrendingMix,
  onClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .width(124.dp)
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
  ) {
    SongArtworkCard(
      artworkTheme = mix.artworkTheme,
      modifier = Modifier
        .size(124.dp),
      cornerRadius = 18.dp,
      showCenterIcon = true,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = mix.title,
      style = MaterialTheme.typography.titleMedium,
      color = Color.White,
      fontSize = 14.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = mix.subtitle,
      color = SoftLavender,
      fontSize = 11.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ArtistAvatarCard(
  artist: ArtistProfile,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(84.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(72.dp)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = listOf(
              Color(artist.artworkTheme.secondaryHex),
              Color(artist.artworkTheme.accentHex),
            ),
          ),
        )
        .border(
          width = 2.dp,
          brush = Brush.linearGradient(listOf(NeonCyan, NeonPurple, ElectricPink)),
          shape = CircleShape,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Person,
        contentDescription = artist.name,
        tint = Color.White.copy(alpha = 0.92f),
        modifier = Modifier.size(34.dp),
      )
    }
    Spacer(modifier = Modifier.height(7.dp))
    Text(
      text = artist.name,
      color = Color.White,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
