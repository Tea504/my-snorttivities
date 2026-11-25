package com.snorttivities.myshit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
        val sharedText = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else null

        setContent {
            SnorttivitiesTheme {
                val navController = rememberNavController()
                val vm: MyShitViewModel = viewModel()
                val uiState by vm.uiState.collectAsState()

                val mediaPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    val audioGranted = if (Build.VERSION.SDK_INT >= 33) {
                        results[Manifest.permission.READ_MEDIA_AUDIO] == true
                    } else {
                        results[Manifest.permission.READ_EXTERNAL_STORAGE] == true
                    }
                    val videoGranted = if (Build.VERSION.SDK_INT >= 33) {
                        results[Manifest.permission.READ_MEDIA_VIDEO] == true
                    } else {
                        results[Manifest.permission.READ_EXTERNAL_STORAGE] == true
                    }
                    if (audioGranted) vm.scanLocalAudio()
                    if (videoGranted) vm.scanLocalVideos()
                }

                LaunchedEffect(Unit) {
                    val permissions = buildList {
                        if (Build.VERSION.SDK_INT >= 33) {
                            add(Manifest.permission.READ_MEDIA_AUDIO)
                            add(Manifest.permission.READ_MEDIA_VIDEO)
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            add(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }
                    }
                    val missing = permissions.filter {
                        androidx.core.content.ContextCompat.checkSelfPermission(
                            this@MainActivity, it
                        ) != PackageManager.PERMISSION_GRANTED
                    }
                    if (missing.isNotEmpty()) mediaPermissionLauncher.launch(missing.toTypedArray())
                    else {
                        vm.scanLocalAudio()
                        vm.scanLocalVideos()
                    }
                }
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                var videoFullscreen by remember { mutableStateOf(false) }
                val fullscreen = currentRoute == "now_playing" ||
                    (currentRoute == "video" && videoFullscreen)

                LaunchedEffect(currentRoute) {
                    if (currentRoute != "video") videoFullscreen = false
                }

                LaunchedEffect(fullscreen) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    if (fullscreen) {
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                }
                DisposableEffect(Unit) {
                    onDispose {
                        WindowCompat.getInsetsController(window, window.decorView)
                            .show(WindowInsetsCompat.Type.systemBars())
                    }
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
                    onNavigate = { route ->
                        navController.navigate(route) { launchSingleTop = true }
                    },
                    onExpandNowPlaying = {
                        navController.navigate("now_playing") { launchSingleTop = true }
                    },
                    onPlayPause = { vm.togglePlayPause() },
                    onNext = { vm.skipNext() },
                    onPrevious = { vm.skipPrevious() }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                uiState = uiState,
                                onSearchChange = vm::updateSearchQuery,
                                onNavigate = { route -> navController.navigate(route) },
                                onPlayTrack = vm::playTrack
                            )
                        }
                        composable("music") {
                            MusicScreen(
                                uiState = uiState,
                                onScanAudio = vm::scanLocalAudio,
                                onPlayTrack = vm::playTrack,
                                onBoostChange = vm::setBoostPercent,
                                onClipGuardToggle = vm::setClipGuardEnabled,
                                onEqPresetSelect = vm::setEqPreset
                            )
                        }
                        composable("now_playing") {
                            NowPlayingScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onPlayPause = vm::togglePlayPause,
                                onNext = vm::skipNext,
                                onPrevious = vm::skipPrevious
                            )
                        }
                        composable("video") {
                            VideoScreen(
                                uiState = uiState,
                                onScanVideos = vm::scanLocalVideos,
                                onSelectVideo = vm::selectVideo,
                                onCloseVideo = vm::clearActiveVideo,
                                onBoostChange = vm::setBoostPercent,
                                isFullscreen = videoFullscreen,
                                onFullscreenChange = { videoFullscreen = it }
                            )
                        }
                        composable("watch_together") {
                            WatchTogetherScreen(
                                uiState = uiState,
                                onRoomCodeChange = vm::updateRoomCode,
                                onJoinRoom = vm::joinWatchRoom,
                                onLeaveRoom = vm::leaveWatchRoom,
                                onTriggerCountdown = vm::startCountdown,
                                onSendChat = vm::sendChatMessage
                            )
                        }
                        composable("streamer") {
                            StreamerScreen(
                                uiState = uiState,
                                onUrlChange = vm::updateStreamUrl,
                                onStreamNow = vm::playStreamUrl,
                                onDownloadNow = vm::enqueueDownload
                            )
                        }
                        composable("studio") {
                            StudioScreen(
                                uiState = uiState,
                                onSelectTrack = vm::selectRecordTrack,
                                onToggleRecord = vm::toggleStudioRecording,
                                onVolumeChange = vm::setStudioTrackVolume,
                                onToggleMute = vm::toggleStudioTrackMute,
                                onToggleSolo = vm::toggleStudioTrackSolo,
                                onToggleMetronome = vm::toggleMetronome,
                                onExportMixdown = vm::exportStudioMixdown
                            )
                        }
                        composable("downloads") {
                            DownloadsScreen(
                                uiState = uiState,
                                onRefresh = vm::refreshDownloads,
                                onDelete = vm::deleteDownload
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                uiState = uiState,
                                onAmpEnabledChange = vm::setAmpEnabled,
                                onClipGuardChange = vm::setClipGuardEnabled,
                                onMaxCapChange = vm::setMaxCapPercent,
                                onSubtitlesChange = vm::toggleSubtitles,
                                onGesturesChange = vm::toggleGestures,
                                onHeadsetControlsChange = vm::toggleHeadsetControls
                            )
                        }
                    }
                }
            }
        }
    }
}
