package com.snorttivities.myshit.viewmodel

import android.app.Application
import android.app.DownloadManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.snorttivities.myshit.data.AudioTrack
import com.snorttivities.myshit.data.DownloadedFile
import com.snorttivities.myshit.data.MediaStoreRepository
import com.snorttivities.myshit.data.VideoItem
import com.snorttivities.myshit.playback.AmpBridge
import com.snorttivities.myshit.playback.PlaybackService
import com.snorttivities.myshit.widget.SnorttivitiesWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudioTrackState(
    val index: Int,
    val name: String,
    val volume: Float = 0.85f,
    val muted: Boolean = false,
    val solo: Boolean = false,
    val hasRecording: Boolean = false
)

data class ChatMessage(
    val sender: String,
    val text: String
)

data class MyShitUiState(
    val tracks: List<AudioTrack> = emptyList(),
    val videos: List<VideoItem> = emptyList(),
    val downloads: List<DownloadedFile> = emptyList(),
    val recentlyPlayed: List<AudioTrack> = emptyList(),
    val activeVideoUri: Uri? = null,
    val activeVideoTitle: String = "",
    val currentTitle: String = "No Track Playing",
    val currentArtist: String = "Snorttivities Vault",
    val isPlaying: Boolean = false,
    val progressFraction: Float = 0f,
    val ampEnabled: Boolean = true,
    val clipGuardEnabled: Boolean = true,
    val maxCapPercent: Int = 200,
    val boostPercent: Int = 100,
    val eqPreset: String = "Flat",
    val searchQuery: String = "",
    val subtitlesEnabled: Boolean = true,
    val gesturesEnabled: Boolean = true,
    val headsetControlsEnabled: Boolean = true,
    val streamUrlInput: String = "",
    val downloadStatusMessage: String = "",
    // Watch Together (Phase 5)
    val roomCode: String = "SNORT-504",
    val inWatchRoom: Boolean = false,
    val countdownSeconds: Int = 0,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage("Host", "Welcome to the Snorttivities Watch Room.")
    ),
    // Multitrack Studio (Phase 5)
    val studioTracks: List<StudioTrackState> = List(5) { idx ->
        StudioTrackState(index = idx + 1, name = "Track ${idx + 1}")
    },
    val isRecording: Boolean = false,
    val activeRecordTrack: Int = 1,
    val metronomeEnabled: Boolean = false,
    val studioBpm: Int = 96,
    val studioStatus: String = "Ready — 5 tracks armed"
)

class MyShitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediaStoreRepository(application)
    private val _uiState = MutableStateFlow(MyShitUiState())
    val uiState: StateFlow<MyShitUiState> = _uiState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    init {
        connectMediaController()
        startProgressLoop()
        if (hasAudioPermission(application)) scanLocalAudio()
        refreshDownloads()
    }

    private fun hasAudioPermission(context: Context): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.Manifest.permission.READ_MEDIA_AUDIO
        } else {
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun connectMediaController() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            _uiState.update { it.copy(isPlaying = isPlaying) }
                        }

                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            val meta = mediaItem?.mediaMetadata
                            if (meta != null) {
                                val title = meta.title?.toString() ?: "Untitled"
                                val artist = meta.artist?.toString() ?: "Unknown Artist"
                                _uiState.update {
                                    it.copy(currentTitle = title, currentArtist = artist)
                                }
                                SnorttivitiesWidgetProvider.pushTrackUpdate(context, title, artist)
                            }
                        }
                    })
                } catch (_: Exception) {
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    private fun startProgressLoop() {
        viewModelScope.launch {
            while (true) {
                val controller = mediaController
                if (controller != null && controller.duration > 0L) {
                    val fraction = (controller.currentPosition.toFloat() / controller.duration.toFloat())
                        .coerceIn(0f, 1f)
                    _uiState.update { it.copy(progressFraction = fraction) }
                }
                delay(500L)
            }
        }
    }

    fun scanLocalAudio() {
        viewModelScope.launch {
            val loaded = repository.loadLocalAudio()
            _uiState.update { it.copy(tracks = loaded) }
        }
    }

    fun scanLocalVideos() {
        viewModelScope.launch {
            val loaded = repository.loadLocalVideos()
            _uiState.update { it.copy(videos = loaded) }
        }
    }

    fun refreshDownloads() {
        viewModelScope.launch {
            val loaded = repository.loadDownloads()
            _uiState.update { it.copy(downloads = loaded) }
        }
    }

    fun playTrack(track: AudioTrack) {
        val controller = mediaController ?: return
        val allTracks = _uiState.value.tracks
        val startIndex = allTracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        val mediaItems = allTracks.map { t ->
            MediaItem.Builder()
                .setUri(t.contentUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist(t.artist)
                        .setAlbumTitle(t.album)
                        .build()
                )
                .build()
        }

        if (mediaItems.isNotEmpty()) {
            controller.setMediaItems(mediaItems, startIndex, 0L)
            controller.prepare()
            controller.play()
        }

        SnorttivitiesWidgetProvider.pushTrackUpdate(getApplication(), track.title, track.artist)

        _uiState.update { state ->
            val updatedRecent = (listOf(track) + state.recentlyPlayed.filter { it.id != track.id }).take(10)
            state.copy(
                currentTitle = track.title,
                currentArtist = track.artist,
                isPlaying = true,
                recentlyPlayed = updatedRecent
            )
        }
    }

    fun playStreamUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        val controller = mediaController ?: return
        val item = MediaItem.Builder()
            .setUri(Uri.parse(trimmed))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle("Stream: ${trimmed.substringAfterLast('/').ifBlank { "Live Media" }}")
                    .setArtist("Snorttivities Streamer")
                    .build()
            )
            .build()
        controller.setMediaItem(item)
        controller.prepare()
        controller.play()
        _uiState.update {
            it.copy(
                currentTitle = "Streaming URL",
                currentArtist = trimmed,
                isPlaying = true
            )
        }
    }

    fun enqueueDownload(url: String) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http")) {
            _uiState.update { it.copy(downloadStatusMessage = "Enter a valid http/https media URL.") }
            return
        }
        try {
            val context = getApplication<Application>()
            val fileName = trimmed.substringAfterLast('/').substringBefore('?').ifBlank {
                "snorttivities_${System.currentTimeMillis()}.mp4"
            }
            val request = DownloadManager.Request(Uri.parse(trimmed))
                .setTitle("My Shit: $fileName")
                .setDescription("Downloading to Snorttivities Vault")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            _uiState.update { it.copy(downloadStatusMessage = "Queued download: $fileName") }
        } catch (e: Exception) {
            _uiState.update { it.copy(downloadStatusMessage = "Download error: ${e.localizedMessage}") }
        }
    }

    fun deleteDownload(path: String) {
        repository.deleteDownload(path)
        refreshDownloads()
    }

    fun selectVideo(video: VideoItem) {
        _uiState.update { it.copy(activeVideoUri = video.contentUri, activeVideoTitle = video.title) }
    }

    fun clearActiveVideo() {
        _uiState.update { it.copy(activeVideoUri = null, activeVideoTitle = "") }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) controller.pause() else controller.play()
    }

    fun skipNext() { mediaController?.seekToNextMediaItem() }
    fun skipPrevious() { mediaController?.seekToPreviousMediaItem() }

    fun setBoostPercent(percent: Int) {
        val cap = _uiState.value.maxCapPercent
        val clamped = percent.coerceIn(0, cap)
        val controller = mediaController
        if (clamped <= 100) {
            controller?.volume = clamped / 100f
            AmpBridge.engine.setBoostPercent(100)
        } else {
            controller?.volume = 1.0f
            AmpBridge.engine.setBoostPercent(clamped)
        }
        _uiState.update { it.copy(boostPercent = clamped) }
    }

    fun setAmpEnabled(enabled: Boolean) {
        AmpBridge.engine.setAmpEnabled(enabled)
        _uiState.update { it.copy(ampEnabled = enabled) }
    }

    fun setClipGuardEnabled(enabled: Boolean) {
        AmpBridge.engine.setClipGuardEnabled(enabled)
        _uiState.update { it.copy(clipGuardEnabled = enabled) }
    }

    fun setMaxCapPercent(cap: Int) {
        AmpBridge.engine.setMaxCapPercent(cap)
        _uiState.update { state ->
            state.copy(maxCapPercent = cap, boostPercent = state.boostPercent.coerceAtMost(cap))
        }
    }

    fun setEqPreset(preset: String) {
        AmpBridge.engine.applyEqPreset(preset)
        _uiState.update { it.copy(eqPreset = preset) }
    }

    fun updateSearchQuery(query: String) { _uiState.update { it.copy(searchQuery = query) } }
    fun updateStreamUrl(url: String) { _uiState.update { it.copy(streamUrlInput = url) } }
    fun toggleSubtitles(enabled: Boolean) { _uiState.update { it.copy(subtitlesEnabled = enabled) } }
    fun toggleGestures(enabled: Boolean) { _uiState.update { it.copy(gesturesEnabled = enabled) } }
    fun toggleHeadsetControls(enabled: Boolean) { _uiState.update { it.copy(headsetControlsEnabled = enabled) } }

    // Phase 5: Watch Together
    fun updateRoomCode(code: String) { _uiState.update { it.copy(roomCode = code.uppercase()) } }
    fun joinWatchRoom() {
        _uiState.update { it.copy(inWatchRoom = true) }
        startCountdown()
    }
    fun leaveWatchRoom() { _uiState.update { it.copy(inWatchRoom = false, countdownSeconds = 0) } }
    fun startCountdown() {
        viewModelScope.launch {
            for (sec in 3 downTo 1) {
                _uiState.update { it.copy(countdownSeconds = sec) }
                delay(1000L)
            }
            _uiState.update { it.copy(countdownSeconds = 0) }
        }
    }
    fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            state.copy(chatMessages = state.chatMessages + ChatMessage("TJ", clean))
        }
    }

    // Phase 5: Multitrack Studio
    fun selectRecordTrack(index: Int) { _uiState.update { it.copy(activeRecordTrack = index) } }
    fun toggleStudioRecording() {
        _uiState.update { state ->
            val nextRec = !state.isRecording
            val updatedTracks = if (!nextRec) {
                state.studioTracks.map {
                    if (it.index == state.activeRecordTrack) it.copy(hasRecording = true) else it
                }
            } else state.studioTracks
            state.copy(
                isRecording = nextRec,
                studioTracks = updatedTracks,
                studioStatus = if (nextRec) "Recording Track ${state.activeRecordTrack}..." else "Saved take on Track ${state.activeRecordTrack}"
            )
        }
    }
    fun setStudioTrackVolume(index: Int, volume: Float) {
        _uiState.update { state ->
            state.copy(studioTracks = state.studioTracks.map {
                if (it.index == index) it.copy(volume = volume) else it
            })
        }
    }
    fun toggleStudioTrackMute(index: Int) {
        _uiState.update { state ->
            state.copy(studioTracks = state.studioTracks.map {
                if (it.index == index) it.copy(muted = !it.muted) else it
            })
        }
    }
    fun toggleStudioTrackSolo(index: Int) {
        _uiState.update { state ->
            state.copy(studioTracks = state.studioTracks.map {
                if (it.index == index) it.copy(solo = !it.solo) else it
            })
        }
    }
    fun toggleMetronome() { _uiState.update { it.copy(metronomeEnabled = !it.metronomeEnabled) } }
    fun exportStudioMixdown() {
        _uiState.update { it.copy(studioStatus = "Exported WAV mixdown to Snorttivities Vault") }
    }

    override fun onCleared() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
