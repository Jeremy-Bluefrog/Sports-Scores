package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AlertSettings
import com.example.data.model.AlertType
import com.example.data.model.ScoreAlertEvent

object LiveNotificationHelper {

    const val CHANNEL_SCORES = "pulse_channel_scores"
    const val CHANNEL_REMINDERS = "pulse_channel_reminders"
    const val EXTRA_MATCH_ID = "extra_match_id"
    private const val GROUP_KEY_ALERTS = "pulse_sport_alerts"

    @Volatile
    private var channelsInitialized = false

    fun ensureChannels(context: Context) {
        if (channelsInitialized) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val scoresChannel = NotificationChannel(
            CHANNEL_SCORES,
            context.getString(R.string.channel_scores_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_scores_desc)
            enableLights(true)
            lightColor = Color.parseColor("#C6FF00")
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 180, 90, 180)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.channel_reminders_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_reminders_desc)
            enableLights(true)
            lightColor = Color.parseColor("#00D4FF")
        }

        manager.createNotificationChannels(listOf(scoresChannel, reminderChannel))
        channelsInitialized = true
    }

    fun hasPermission(context: Context): Boolean {
        val systemEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!systemEnabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postScoreNotification(
        context: Context,
        event: ScoreAlertEvent,
        notificationId: Int
    ): Boolean {
        ensureChannels(context)
        if (!hasPermission(context)) return false

        val channelId = when (event.type) {
            AlertType.KICKOFF -> CHANNEL_REMINDERS
            AlertType.SCORE, AlertType.LEAD_CHANGE, AlertType.FINAL, AlertType.TEST -> CHANNEL_SCORES
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_MATCH_ID, event.match.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val accentColor = when (event.type) {
            AlertType.LEAD_CHANGE -> Color.parseColor("#FF3B5C")
            AlertType.KICKOFF -> Color.parseColor("#00D4FF")
            AlertType.FINAL -> Color.parseColor("#FFB800")
            else -> Color.parseColor("#C6FF00")
        }

        // Collapse repeated scoring alerts for the same match instead of spamming the notification shade
        val resolvedId = when (event.type) {
            AlertType.TEST -> notificationId
            else -> event.match.id.hashCode() and 0x7FFFFFFF
        }

        val criticalChipText = "${event.match.awayTeam.scoreText}-${event.match.homeTeam.scoreText}"
            .takeIf {
                (event.type == AlertType.SCORE || event.type == AlertType.LEAD_CHANGE) &&
                    event.match.awayTeam.scoreText.isNotBlank() &&
                    event.match.homeTeam.scoreText.isNotBlank()
            }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(event.title)
            .setContentText(event.body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${event.body}\n點擊即時查看戰況與數據")
                    .setSummaryText(event.match.league.displayName)
            )
            .setColor(accentColor)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setGroup(GROUP_KEY_ALERTS)
            .setOnlyAlertOnce(event.type == AlertType.SCORE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_media_play,
                "查看戰況",
                pendingIntent
            )

        if (Build.VERSION.SDK_INT >= 36 && criticalChipText != null) {
            builder
                .setRequestPromotedOngoing(true)
                .setShortCriticalText(criticalChipText)
        }

        return try {
            NotificationManagerCompat.from(context).notify(resolvedId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
