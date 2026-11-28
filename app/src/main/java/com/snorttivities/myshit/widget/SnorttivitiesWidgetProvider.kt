package com.snorttivities.myshit.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.snorttivities.myshit.MainActivity
import com.snorttivities.myshit.R
import com.snorttivities.myshit.playback.PlaybackService

class SnorttivitiesWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        for (appWidgetId in appWidgetIds) {
            updateWidget(
                context,
                appWidgetManager,
                appWidgetId,
                prefs.getString(KEY_TITLE, "My Shit Vault") ?: "My Shit Vault",
                prefs.getString(KEY_ARTIST, "Tap play to start listening") ?: "Tap play to start listening",
                prefs.getBoolean(KEY_IS_PLAYING, false)
            )
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action !in setOf(ACTION_PREVIOUS, ACTION_PLAY_PAUSE, ACTION_NEXT)) return

        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            try {
                val controller = future.get()
                when (action) {
                    ACTION_PREVIOUS -> controller.seekToPreviousMediaItem()
                    ACTION_NEXT -> controller.seekToNextMediaItem()
                    ACTION_PLAY_PAUSE -> if (controller.isPlaying) controller.pause() else controller.play()
                }
            } catch (_: Exception) {
                // The service may not be running yet; opening the app remains available from the widget.
            } finally {
                MediaController.releaseFuture(future)
            }
        }, MoreExecutors.directExecutor())
    }

    companion object {
        private const val PREFS_NAME = "snorttivities_widget"
        private const val KEY_TITLE = "title"
        private const val KEY_ARTIST = "artist"
        private const val KEY_IS_PLAYING = "is_playing"

        const val ACTION_PREVIOUS = "com.snorttivities.myshit.widget.PREVIOUS"
        const val ACTION_PLAY_PAUSE = "com.snorttivities.myshit.widget.PLAY_PAUSE"
        const val ACTION_NEXT = "com.snorttivities.myshit.widget.NEXT"

        fun pushTrackUpdate(context: Context, title: String, artist: String, isPlaying: Boolean? = null) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_TITLE, title)
                .putString(KEY_ARTIST, artist)
                .apply {
                    if (isPlaying != null) putBoolean(KEY_IS_PLAYING, isPlaying)
                }
                .apply()
            updateAllWidgets(context)
        }

        fun pushPlaybackState(context: Context, isPlaying: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_IS_PLAYING, isPlaying).apply()
            updateAllWidgets(context)
        }

        private fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, SnorttivitiesWidgetProvider::class.java)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val title = prefs.getString(KEY_TITLE, "My Shit Vault") ?: "My Shit Vault"
            val artist = prefs.getString(KEY_ARTIST, "Tap play to start listening") ?: "Tap play to start listening"
            val isPlaying = prefs.getBoolean(KEY_IS_PLAYING, false)
            manager.getAppWidgetIds(component).forEach { id ->
                updateWidget(context, manager, id, title, artist, isPlaying)
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            title: String,
            artist: String,
            isPlaying: Boolean
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_snorttivities)
            views.setTextViewText(R.id.widget_track_title, title)
            views.setTextViewText(R.id.widget_track_artist, artist)
            views.setImageViewResource(
                R.id.widget_play_pause,
                if (isPlaying) R.drawable.widget_pause else R.drawable.widget_play
            )

            val launchIntent = Intent(context, MainActivity::class.java)
            val launchPendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_track_title, launchPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_track_artist, launchPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_previous, actionPendingIntent(context, ACTION_PREVIOUS, 1))
            views.setOnClickPendingIntent(R.id.widget_play_pause, actionPendingIntent(context, ACTION_PLAY_PAUSE, 2))
            views.setOnClickPendingIntent(R.id.widget_next, actionPendingIntent(context, ACTION_NEXT, 3))
            manager.updateAppWidget(appWidgetId, views)
        }

        private fun actionPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, SnorttivitiesWidgetProvider::class.java).setAction(action)
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
