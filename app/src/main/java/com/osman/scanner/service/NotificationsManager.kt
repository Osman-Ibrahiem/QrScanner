package com.osman.scanner.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.osman.core_ui.utils.hasPermission
import com.osman.scanner.MainActivity
import com.osman.scanner.R

object NotificationsManager {


    @RequiresApi(Build.VERSION_CODES.O)
    private fun Context.createChannel(): NotificationChannel {
        val channelId = getString(R.string.general_channel_id)
        val channelTitle = getString(R.string.general_channel_title)
        val channelDescription = getString(R.string.general_channel_description)
        val importance: Int = NotificationManager.IMPORTANCE_HIGH

        val channel = NotificationChannel(channelId, channelTitle, importance)
        channel.description = channelDescription
        channel.enableLights(true)
        channel.lightColor = Color.LTGRAY
        channel.vibrationPattern = longArrayOf(1000, 1000, 1000, 1000, 1000)
        channel.importance = importance
        channel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        channel.enableVibration(true)
        return channel
    }

    fun createNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int,
    ): Notification {
        val channelId = context.getString(R.string.general_channel_id)
        val importance: Int = NotificationManager.IMPORTANCE_HIGH

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = context.createChannel()
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(importance)
            .setAutoCancel(true)
            .setGroup(context.packageName)
            .setGroupSummary(true)
            .setLights(Color.LTGRAY, 3000, 3000)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setContentIntent(pendingIntent)
            .build()

    }

    fun notify(context: Context, title: String, body: String, notificationId: Int) {
        val notification = createNotification(
            context = context,
            title = title,
            body = body,
            notificationId = notificationId,
        )
        notify(context, notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    fun notify(context: Context, id: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
                NotificationManagerCompat.from(context).notify(id, notification)
            }
        } else {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }

    fun cancel(context: Context, id: Int) {
        NotificationManagerCompat.from(context).cancel(id)
    }
}