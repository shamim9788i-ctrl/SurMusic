package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.SurMusicCatalog
import com.example.data.model.Song
import com.example.ui.ExploreFilter
import com.example.ui.SurMusicViewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.SurMusicBrandWordmark
import com.example.ui.components.SurMusicHeadphoneEmblem
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CardPurpleSurface
import com.example.ui.theme.ElevatedPurpleSurface
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurMusicTheme
import com.example.ui.theme.VoidPurple

const val ROUTE_SPLASH = "splash"
const val ROUTE_HOME = "home"
const val ROUTE_EXPLORE = "explore"
const val ROUTE_LIBRARY = "library"
const val ROUTE_DOWNLOADS = "downloads"
const val ROUTE_PLAYLISTS = "playlists"
const val ROUTE_NOW_PLAYING = "now_playing"

private data class BottomNavTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val bottomTabs = listOf(
  BottomNavTab(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
  BottomNavTab(ROUTE_EXPLORE, R.string.nav_explore, Icons.Rounded.MusicNote, Icons.Outlined.MusicNote, "nav_explore"),
  BottomNavTab(ROUTE_LIBRARY, R.string.nav_library, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library"),
  BottomNavTab(ROUTE_DOWNLOADS, R.string.nav_download, Icons.Rounded.Download, Icons.Outlined.Download, "nav_download"),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      SurMusicTheme {
        SurMusicApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurMusicApp(
  viewModel: SurMusicViewModel = viewModel(),
) {
  val context = LocalContext.current
  val navController = rememberNavController()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  var showMenuSheet by remember { mutableStateOf(false) }
  var songForPlaylistPicker by remember { mutableStateOf<Song?>(null) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { /* Playback proceeds whether notification permission is granted or denied */ }

  val audioImportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri: Uri? ->
    if (uri != null) {
      viewModel.importLocalAudio(uri)
    }
  }

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val showChrome = currentRoute != null &&
    currentRoute != ROUTE_SPLASH &&
    currentRoute != ROUTE_NOW_PLAYING

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(ROUTE_HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun requestNotificationPermissionIfNeeded() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VoidPurple)) {
    val isWideScreen = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (showChrome && isWideScreen) {
        NavigationRail(
          containerColor = NavBarSurface,
          modifier = Modifier.fillMaxHeight(),
        ) {
          Spacer(modifier = Modifier.height(16.dp))
          bottomTabs.forEach { tab ->
            val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = { Text(stringResource(tab.labelRes)) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = NeonPurple,
                selectedTextColor = NeonPurple,
                unselectedIconColor = SoftLavender,
                unselectedTextColor = SoftLavender,
                indicatorColor = NeonPurple.copy(alpha = 0.18f),
              ),
              modifier = Modifier.testTag(tab.testTag),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = VoidPurple,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (showChrome) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(NavBarSurface),
            ) {
              uiState.currentSong?.let { activeSong ->
                MiniPlayerBar(
                  song = activeSong,
                  isPlaying = uiState.isPlaying,
                  positionMs = uiState.positionMs,
                  durationMs = uiState.durationMs,
                  onBarClick = { navController.navigate(ROUTE_NOW_PLAYING) },
                  onPlayPauseClick = { viewModel.togglePlayPause() },
                  onNextClick = { viewModel.skipNext() },
                )
              }
              if (!isWideScreen) {
                NavigationBar(
                  containerColor = NavBarSurface,
                  windowInsets = WindowInsets.navigationBars,
                ) {
                  bottomTabs.forEach { tab ->
                    val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                      selected = selected,
                      onClick = { navigateToTab(tab.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = stringResource(tab.labelRes),
                        )
                      },
                      label = {
                        Text(
                          text = stringResource(tab.labelRes),
                          fontSize = 11.sp,
                          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                      },
                      colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonPurple,
                        selectedTextColor = NeonPurple,
                        unselectedIconColor = SoftLavender,
                        unselectedTextColor = SoftLavender,
                        indicatorColor = NeonPurple.copy(alpha = 0.2f),
                      ),
                      modifier = Modifier.testTag(tab.testTag),
                    )
                  }
                }
              }
            }
          }
        },
      ) { innerPadding ->
        val contentModifier = if (currentRoute == ROUTE_SPLASH || currentRoute == ROUTE_NOW_PLAYING) {
          Modifier.fillMaxSize()
        } else {
          Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(innerPadding)
        }

        Box(modifier = contentModifier) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_SPLASH,
          ) {
            composable(ROUTE_SPLASH) {
              SplashScreen(
                onSplashComplete = {
                  requestNotificationPermissionIfNeeded()
                  navController.navigate(ROUTE_HOME) {
                    popUpTo(ROUTE_SPLASH) { inclusive = true }
                  }
                },
              )
            }

            composable(ROUTE_HOME) {
              HomeScreen(
                uiState = uiState,
                onOpenMenu = { showMenuSheet = true },
                onOpenSearch = { navigateToTab(ROUTE_EXPLORE) },
                onPlayHeroMix = {
                  SurMusicCatalog.trendingMixes.firstOrNull()?.let { viewModel.playMix(it) }
                  navController.navigate(ROUTE_NOW_PLAYING)
                },
                onPlayMix = { mix ->
                  viewModel.playMix(mix)
                  navController.navigate(ROUTE_NOW_PLAYING)
                },
                onSelectArtist = { artist ->
                  viewModel.filterByArtist(artist.name)
                  navigateToTab(ROUTE_EXPLORE)
                },
                onSeeAllTrending = {
                  viewModel.setExploreFilter(ExploreFilter.VIRAL)
                  navigateToTab(ROUTE_EXPLORE)
                },
                onSeeAllArtists = {
                  viewModel.setExploreFilter(ExploreFilter.ARTISTS)
                  navigateToTab(ROUTE_EXPLORE)
                },
                onPlaySong = { song ->
                  viewModel.playSong(song, uiState.allSongs)
                },
                onToggleLike = { viewModel.toggleLike(it) },
                onToggleOffline = { viewModel.toggleOfflineSave(it) },
                onAddToPlaylist = { songForPlaylistPicker = it },
              )
            }

            composable(ROUTE_EXPLORE) {
              val filtered = remember(uiState.allSongs, uiState.searchQuery, uiState.exploreFilter, uiState.selectedArtistFilter) {
                viewModel.filteredSongs()
              }
              ExploreScreen(
                uiState = uiState,
                filteredSongs = filtered,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onSelectFilter = { viewModel.setExploreFilter(it) },
                onPlaySong = { song, queue -> viewModel.playSong(song, queue) },
                onToggleLike = { viewModel.toggleLike(it) },
                onToggleOffline = { viewModel.toggleOfflineSave(it) },
                onAddToPlaylist = { songForPlaylistPicker = it },
              )
            }

            composable(ROUTE_LIBRARY) {
              LibraryScreen(
                uiState = uiState,
                onOpenPlaylists = { navController.navigate(ROUTE_PLAYLISTS) },
                onOpenArtists = {
                  viewModel.setExploreFilter(ExploreFilter.ARTISTS)
                  navigateToTab(ROUTE_EXPLORE)
                },
                onImportLocalAudio = {
                  audioImportLauncher.launch(arrayOf("audio/*"))
                },
                onPlaySong = { song, queue -> viewModel.playSong(song, queue) },
                onToggleLike = { viewModel.toggleLike(it) },
                onToggleOffline = { viewModel.toggleOfflineSave(it) },
                onAddToPlaylist = { songForPlaylistPicker = it },
                onSetSleepTimer = { viewModel.setSleepTimer(it) },
              )
            }

            composable(ROUTE_DOWNLOADS) {
              DownloadsScreen(
                uiState = uiState,
                onPlayOfflineSong = { song, queue -> viewModel.playSong(song, queue) },
                onRemoveDownload = { viewModel.toggleOfflineSave(it) },
                onClearAllDownloads = { viewModel.clearAllDownloads() },
                onSaveFeaturedOffline = {
                  uiState.allSongs.take(2).forEach { viewModel.toggleOfflineSave(it) }
                },
              )
            }

            composable(ROUTE_PLAYLISTS) {
              PlaylistsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onPlayPlaylist = { playlist ->
                  viewModel.playPlaylist(playlist)
                  if (playlist.songIds.isNotEmpty()) {
                    navController.navigate(ROUTE_NOW_PLAYING)
                  }
                },
                onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                onDeletePlaylist = { id -> viewModel.deletePlaylist(id) },
              )
            }

            composable(ROUTE_NOW_PLAYING) {
              NowPlayingScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onSeekTo = { viewModel.seekTo(it) },
                onSkipNext = { viewModel.skipNext() },
                onSkipPrevious = { viewModel.skipPrevious() },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onCycleRepeat = { viewModel.cycleRepeatMode() },
                onToggleLike = { viewModel.toggleLike(it) },
                onToggleOffline = { viewModel.toggleOfflineSave(it) },
                onOpenPlaylistPicker = { songForPlaylistPicker = it },
                onPlayQueueSong = { song -> viewModel.playSong(song, uiState.queue) },
              )
            }
          }
        }
      }
    }
  }

  // Quick Menu Sheet (opened from Home top-left menu icon)
  if (showMenuSheet) {
    ModalBottomSheet(
      onDismissRequest = { showMenuSheet = false },
      containerColor = ElevatedPurpleSurface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 10.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          SurMusicHeadphoneEmblem(size = 44.dp)
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            SurMusicBrandWordmark(fontSize = 22.sp, italic = true)
            Text(stringResource(R.string.tagline), color = SoftLavender, fontSize = 12.sp)
          }
        }
        Spacer(modifier = Modifier.height(18.dp))

        QuickSheetRow(
          icon = Icons.AutoMirrored.Rounded.QueueMusic,
          title = "Smart Playlists",
          subtitle = "Tanvir Evan, Arijit Singh & Custom Lists",
          onClick = {
            showMenuSheet = false
            navController.navigate(ROUTE_PLAYLISTS)
          },
        )
        QuickSheetRow(
          icon = Icons.Rounded.Download,
          title = "Offline Downloads (${uiState.downloadedTracks.size})",
          subtitle = "Play saved tracks without internet",
          onClick = {
            showMenuSheet = false
            navigateToTab(ROUTE_DOWNLOADS)
          },
        )
        QuickSheetRow(
          icon = Icons.Rounded.GraphicEq,
          title = "Follow @shamim_1514 on TikTok",
          subtitle = "Open creator TikTok profile",
          trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
          onClick = {
            showMenuSheet = false
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SurMusicCatalog.TIKTOK_CREATOR_URL))
            runCatching { context.startActivity(intent) }
          },
        )
        Spacer(modifier = Modifier.height(22.dp))
      }
    }
  }

  // Add to Playlist Picker Sheet
  songForPlaylistPicker?.let { targetSong ->
    ModalBottomSheet(
      onDismissRequest = { songForPlaylistPicker = null },
      containerColor = ElevatedPurpleSurface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Text(
          text = "Add \"${targetSong.title}\" to Playlist",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(12.dp))
        val editablePlaylists = uiState.playlists.filter { !it.isBuiltIn || it.id == -100L }
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.height(220.dp),
        ) {
          items(editablePlaylists, key = { it.id }) { pl ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardPurpleSurface)
                .clickable {
                  viewModel.addSongToPlaylist(pl.id, targetSong.id)
                  songForPlaylistPicker = null
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, tint = NeonCyan)
              Spacer(modifier = Modifier.width(12.dp))
              Text(pl.name, color = Color.White, modifier = Modifier.weight(1f))
              Text("${pl.songIds.size}", color = SoftLavender, fontSize = 12.sp)
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
          onClick = {
            viewModel.createPlaylist("My Neon Mix", initialSongId = targetSong.id)
            songForPlaylistPicker = null
          },
        ) {
          Icon(Icons.Rounded.Add, null, tint = NeonPurple)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Create New \"My Neon Mix\" & Add", color = NeonCyan)
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun QuickSheetRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  trailingIcon: ImageVector? = null,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 5.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(CardPurpleSurface)
      .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, null, tint = NeonCyan, modifier = Modifier.size(24.dp))
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
      Text(subtitle, color = SoftLavender, fontSize = 12.sp)
    }
    if (trailingIcon != null) {
      Icon(trailingIcon, null, tint = SoftLavender, modifier = Modifier.size(18.dp))
    }
  }
}
