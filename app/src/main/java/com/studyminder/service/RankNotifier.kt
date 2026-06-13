package com.studyminder.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.studyminder.R
import com.studyminder.data.model.Rank
import com.studyminder.ui.MainActivity

/**
 * Posts a celebratory notification whenever the user reaches a new rank
 * in the StudyMinder Arcane Rank System.
 */
object RankNotifier {

    const val CHANNEL_ID = "studyminder_rank"
    const val EXTRA_OPEN_TAB = "open_tab"
    const val TAB_RANK = "rank"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID, "Rank Up!",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Celebrates when you reach a new StudyMinder rank"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200, 100, 400)
                enableLights(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun showRankUpNotification(context: Context, rank: Rank) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_RANK)
        }
        val contentPending = PendingIntent.getActivity(
            context, 900000,
            openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🎉 Rank Up! ${rank.tier} ${rank.title}")
            .setContentText(rank.quote)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("You have ascended to ${rank.tier} ${rank.title}!\n\n\"${rank.quote}\"")
            )
            .setColor(rank.glowColor)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(longArrayOf(0, 200, 100, 200, 100, 400))
            .setSound(soundUri)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        nm.notify(rank.ordinal + 800000, notification)
    }
}
