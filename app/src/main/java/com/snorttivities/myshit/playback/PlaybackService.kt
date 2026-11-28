package com.snorttivities.myshit.playback

import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.snorttivities.myshit.MainActivity

object AmpBridge {
    val engine = AudioAmpEngine()
}

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                AmpBridge.engine.attach(audioSessionId)
            }
        })
        if (exoPlayer.audioSessionId != C.AUDIO_SESSION_ID_UNSET) AmpBridge.engine.attach(exoPlayer.audioSessionId)

        player = exoPlayer
        try {
            val sessionIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val sessionActivity = PendingIntent.getActivity(
                this,
                0,
                sessionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            mediaSession = MediaSession.Builder(this, exoPlayer)
                .setSessionActivity(sessionActivity)
                .build()
        } catch (error: RuntimeException) {
            player = null
            exoPlayer.release()
            AmpBridge.engine.release()
            Log.e(TAG, "Unable to create media session", error)
            throw error
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        val session = mediaSession
        mediaSession = null
        session?.release()
        val exoPlayer = player
        player = null
        exoPlayer?.release()
        AmpBridge.engine.release()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "PlaybackService"
    }
}
