package com.snorttivities.myshit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.snorttivities.myshit.ui.components.SnorttivitiesShell
import com.snorttivities.myshit.ui.screens.*
import com.snorttivities.myshit.ui.theme.SnorttivitiesTheme
import com.snorttivities.myshit.viewmodel.MyShitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedText = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") intent.getStringExtra(Intent.EXTRA_TEXT) else null

        setContent {
            SnorttivitiesTheme {
                val navController = rememberNavController()
                val vm: MyShitViewModel = viewModel()
                val uiState by vm.uiState.collectAsState()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route ?: "home"
                var videoFullscreen by remember { mutableStateOf(false) }
                val fullscreen = currentRoute == "now_playing" || (currentRoute == "video" && videoFullscreen)

                LaunchedEffect(currentRoute) { if (currentRoute != "video") videoFullscreen = false }
                LaunchedEffect(fullscreen) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    if (fullscreen) controller.hide(WindowInsetsCompat.Type.systemBars()) else controller.show(WindowInsetsCompat.Type.systemBars())
                }
                DisposableEffect(Unit) {
                    onDispose { WindowCompat.getInsetsController(window, window.decorView).show(WindowInsetsCompat.Type.systemBars()) }
                }
                LaunchedEffect(sharedText) {
                    if (!sharedText.isNullOrBlank()) {
                        vm.updateStreamUrl(sharedText)
                        navController.navigate("streamer")
                    }
                }

                SnorttivitiesShell(
                    uiState = uiState,
                    isFullscreen = fullscreen,
                    currentRoute = currentRoute,
                    onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } },
                    onExpandNowPlaying = { navController.navigate("now_playing") { launchSingleTop = true } },
                    onPlayPause = vm::togglePlayPause,
                    onNext = vm::skipNext,
                    onPrevious = vm::skipPrevious
                ) { innerPadding ->
                    NavHost(navController = navController, startDestination = "home", modifier = Modifier.padding(innerPadding)) {
                        composable("home") {
                            SnorttivitiesHomeScreen(
                                uiState = uiState,
                                onSearchChange = vm::updateSearchQuery,
                                onNavigate = { route -> navController.navigate(route) },
                                onPlayTrack = vm::playTrack,
                                onPlayPause = vm::togglePlayPause,
                                onNext = vm::skipNext,
                                onPrevious = vm::skipPrevious
                            )
                        }
                        composable("music") {
                            MusicScreen(uiState, vm::scanLocalAudio, vm::playTrack, vm::setBoostPercent, vm::setClipGuardEnabled, vm::setEqPreset)
                        }
                        composable("now_playing") {
                            NowPlayingScreen(uiState, { navController.popBackStack() }, vm::togglePlayPause, vm::skipNext, vm::skipPrevious)
                        }
                        composable("video") {
                            VideoScreen(uiState, vm::scanLocalVideos, vm::selectVideo, vm::clearActiveVideo, vm::setBoostPercent, videoFullscreen) { videoFullscreen = it }
                        }
                        composable("watch_together") {
                            WatchTogetherScreen(uiState, vm::updateRoomCode, vm::joinWatchRoom, vm::leaveWatchRoom, vm::startCountdown, vm::sendChatMessage)
                        }
                        composable("streamer") {
                            StreamerScreen(uiState, vm::updateStreamUrl, vm::playStreamUrl, vm::enqueueDownload)
                        }
                        composable("studio") {
                            StudioScreen(uiState, vm::selectRecordTrack, vm::toggleStudioRecording, vm::setStudioTrackVolume, vm::toggleStudioTrackMute, vm::toggleStudioTrackSolo, vm::toggleMetronome, vm::exportStudioMixdown)
                        }
                        composable("downloads") { DownloadsScreen(uiState, vm::refreshDownloads, vm::deleteDownload) }
                        composable("settings") {
                            SettingsScreen(uiState, vm::setAmpEnabled, vm::setClipGuardEnabled, vm::setMaxCapPercent, vm::toggleSubtitles, vm::toggleGestures, vm::toggleHeadsetControls)
                        }
                    }
                }
            }
        }
    }
}
