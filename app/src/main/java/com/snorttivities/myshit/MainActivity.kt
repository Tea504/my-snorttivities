package com.snorttivities.myshit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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

                LaunchedEffect(sharedText) {
                    if (!sharedText.isNullOrBlank()) {
                        vm.updateStreamUrl(sharedText)
                        navController.navigate("streamer")
                    }
                }

                SnorttivitiesShell(
                    uiState = uiState,
                    onNavigate = { route ->
                        navController.navigate(route) { launchSingleTop = true }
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
                        composable("video") {
                            VideoScreen(
                                uiState = uiState,
                                onScanVideos = vm::scanLocalVideos,
                                onSelectVideo = vm::selectVideo,
                                onCloseVideo = vm::clearActiveVideo,
                                onBoostChange = vm::setBoostPercent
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
