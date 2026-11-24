package com.snorttivities.myshit.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.snorttivities.myshit.data.VideoItem
import com.snorttivities.myshit.ui.theme.*
import com.snorttivities.myshit.viewmodel.MyShitUiState

@OptIn(UnstableApi::class)
@Composable
fun VideoScreen(
    uiState: MyShitUiState,
    onScanVideos: () -> Unit,
    onSelectVideo: (VideoItem) -> Unit,
    onCloseVideo: () -> Unit,
    onBoostChange: (Int) -> Unit,
    isFullscreen: Boolean,
    onFullscreenChange: (Boolean) -> Unit
) {
    val videoPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_VIDEO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onScanVideos()
    }
    BackHandler(enabled = isFullscreen) {
        onFullscreenChange(false)
    }

    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    val resizeLabel = when (resizeMode) {
        AspectRatioFrameLayout.RESIZE_MODE_FILL -> "FILL"
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "ZOOM"
        else -> "FIT"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .then(if (isFullscreen) Modifier else Modifier.padding(16.dp)),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.activeVideoUri != null) {
            val context = LocalContext.current
            val videoPlayer = remember(uiState.activeVideoUri) {
                ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(uiState.activeVideoUri))
                    prepare()
                    playWhenReady = true
                }
            }
            DisposableEffect(videoPlayer) {
                onDispose { videoPlayer.release() }
            }

            if (isFullscreen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = videoPlayer
                                this.resizeMode = resizeMode
                            }
                        },
                        update = { view ->
                            view.player = videoPlayer
                            view.resizeMode = resizeMode
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { onFullscreenChange(false) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit fullscreen", tint = Color.White)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.activeVideoTitle,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        resizeMode = when (resizeMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                            AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    }) {
                        Text(resizeLabel, color = AntiqueGold, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onFullscreenChange(true) }) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Enter fullscreen", tint = AntiqueGold)
                    }
                    IconButton(onClick = onCloseVideo) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = CreamText)
                    }
                }

                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = videoPlayer
                            this.resizeMode = resizeMode
                        }
                    },
                    update = { view -> view.resizeMode = resizeMode },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, GoldBorderBrush, RoundedCornerShape(14.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Video Volume Boost: ${uiState.boostPercent}%", color = MutedGoldText, fontSize = 12.sp)
                    Row {
                        TextButton(onClick = { videoPlayer.seekBack() }) { Text("-10s", color = AntiqueGold) }
                        TextButton(onClick = { videoPlayer.seekForward() }) { Text("+10s", color = AntiqueGold) }
                        TextButton(onClick = { onBoostChange((uiState.boostPercent + 25).coerceAtMost(uiState.maxCapPercent)) }) {
                            Text("+25% AMP", color = NeonPurple)
                        }
                    }
                }
            }
        }

        if (!isFullscreen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("LOCAL VIDEOS (${uiState.videos.size})", color = AntiqueGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { launcher.launch(videoPermission) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Scan Videos", color = Color.White, fontSize = 12.sp)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.videos.isEmpty()) {
                    item {
                        SnorttivitiesCard {
                            Text(
                                "Tap 'Scan Videos' to load local MP4, MKV, and MOV files with 200% boost and aspect-ratio controls.",
                                color = MutedGoldText,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    items(uiState.videos) { video ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LeatherCard)
                                .border(1.dp, BurnishedGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable { onSelectVideo(video) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = AntiqueGold)
                            Spacer(Modifier.width(12.dp))
                            Text(video.title, color = CreamText, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = BrightGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StreamerScreen(
    uiState: MyShitUiState,
    onUrlChange: (String) -> Unit,
    onStreamNow: (String) -> Unit,
    onDownloadNow: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("STREAMER & DOWNLOADER", color = BrightGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        SnorttivitiesCard {
            Text("Paste any direct audio/video URL to stream in-app or save offline to your Downloads Vault.", color = MutedGoldText, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = uiState.streamUrlInput,
                onValueChange = onUrlChange,
                placeholder = { Text("https://example.com/track.mp3", color = MutedGoldText) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = BurnishedGold,
                    focusedTextColor = CreamText,
                    unfocusedTextColor = CreamText
                )
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onStreamNow(uiState.streamUrlInput) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Stream Now", color = Color.White)
                }
                Button(
                    onClick = { onDownloadNow(uiState.streamUrlInput) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold)
                ) {
                    Text("Download", color = Obsidian, fontWeight = FontWeight.Bold)
                }
            }
            if (uiState.downloadStatusMessage.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(uiState.downloadStatusMessage, color = BrightGold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun DownloadsScreen(
    uiState: MyShitUiState,
    onRefresh: () -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("DOWNLOADS VAULT (${uiState.downloads.size})", color = BrightGold, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                TextButton(onClick = onRefresh) { Text("Refresh", color = AntiqueGold) }
            }
        }
        if (uiState.downloads.isEmpty()) {
            item {
                SnorttivitiesCard {
                    Text("No offline downloads yet. Paste a link in Streamer to save files here.", color = MutedGoldText, fontSize = 13.sp)
                }
            }
        } else {
            items(uiState.downloads) { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LeatherCard)
                        .border(1.dp, BurnishedGold, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FileDownloadDone, contentDescription = null, tint = AntiqueGold)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(file.name, color = CreamText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${file.sizeBytes / 1024} KB", color = MutedGoldText, fontSize = 11.sp)
                    }
                    IconButton(onClick = { onDelete(file.path) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = OverdriveMagenta)
                    }
                }
            }
        }
    }
}

@Composable
fun WatchTogetherScreen(
    uiState: MyShitUiState,
    onRoomCodeChange: (String) -> Unit,
    onJoinRoom: () -> Unit,
    onLeaveRoom: () -> Unit,
    onTriggerCountdown: () -> Unit,
    onSendChat: (String) -> Unit
) {
    var chatDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("WATCH TOGETHER", color = BrightGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        SnorttivitiesCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.roomCode,
                    onValueChange = onRoomCodeChange,
                    label = { Text("Room Code", color = MutedGoldText) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = BurnishedGold,
                        focusedTextColor = CreamText,
                        unfocusedTextColor = CreamText
                    )
                )
                Button(
                    onClick = { if (uiState.inWatchRoom) onLeaveRoom() else onJoinRoom() },
                    colors = ButtonDefaults.buttonColors(containerColor = if (uiState.inWatchRoom) OverdriveMagenta else RoyalPurple)
                ) {
                    Text(if (uiState.inWatchRoom) "Leave" else "Join", color = Color.White)
                }
            }

            if (uiState.inWatchRoom) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.countdownSeconds > 0) "SYNCING IN ${uiState.countdownSeconds}..." else "ROOM LIVE: ${uiState.roomCode}",
                        color = if (uiState.countdownSeconds > 0) OverdriveMagenta else BrightGold,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onTriggerCountdown) { Text("3-2-1 Sync", color = AntiqueGold) }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(uiState.chatMessages) { msg ->
                SnorttivitiesCard {
                    Text("${msg.sender}: ${msg.text}", color = CreamText, fontSize = 13.sp)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = chatDraft,
                onValueChange = { chatDraft = it },
                placeholder = { Text("Say something in room...", color = MutedGoldText) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = BurnishedGold,
                    focusedTextColor = CreamText,
                    unfocusedTextColor = CreamText
                )
            )
            IconButton(onClick = {
                onSendChat(chatDraft)
                chatDraft = ""
            }) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = BrightGold)
            }
        }
    }
}

@Composable
fun StudioScreen(
    uiState: MyShitUiState,
    onSelectTrack: (Int) -> Unit,
    onToggleRecord: () -> Unit,
    onVolumeChange: (Int, Float) -> Unit,
    onToggleMute: (Int) -> Unit,
    onToggleSolo: (Int) -> Unit,
    onToggleMetronome: () -> Unit,
    onExportMixdown: () -> Unit
) {
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onToggleRecord()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SnorttivitiesCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("MULTITRACK STUDIO (TJ)", color = BrightGold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text(uiState.studioStatus, color = MutedGoldText, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        colors = ButtonDefaults.buttonColors(containerColor = if (uiState.isRecording) OverdriveMagenta else RoyalPurple)
                    ) {
                        Text(if (uiState.isRecording) "STOP" else "REC T${uiState.activeRecordTrack}", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.metronomeEnabled,
                        onClick = onToggleMetronome,
                        label = { Text("Metronome ${uiState.studioBpm} BPM") }
                    )
                    Button(
                        onClick = onExportMixdown,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold)
                    ) {
                        Text("Export WAV", color = Obsidian, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        items(uiState.studioTracks) { track ->
            SnorttivitiesCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${track.name}${if (track.hasRecording) " • Recorded" else ""}",
                        color = if (uiState.activeRecordTrack == track.index) BrightGold else CreamText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onSelectTrack(track.index) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = track.muted, onClick = { onToggleMute(track.index) }, label = { Text("M") })
                        FilterChip(selected = track.solo, onClick = { onToggleSolo(track.index) }, label = { Text("S") })
                    }
                }
                Slider(
                    value = track.volume,
                    onValueChange = { onVolumeChange(track.index, it) },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = AntiqueGold, activeTrackColor = RoyalPurple)
                )
            }
        }
    }
}
