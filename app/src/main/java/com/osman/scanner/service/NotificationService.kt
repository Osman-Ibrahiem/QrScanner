package com.osman.scanner.service

import com.google.firebase.messaging.RemoteMessage
import com.osman.scanner.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationService : BaseFirebaseMessagingService() {

    private var generalId = 1

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        try {
            val notification = message.notification
            val data = message.data

            var title: String? = null
            var body: String? = null

            if (!notification?.title.isNullOrEmpty())
                title = notification.title
            if (!notification?.body.isNullOrEmpty())
                body = notification.body

            if (data.containsKey("Title") || data.containsKey("title"))
                title = data["Title"] ?: data["title"]
            if (data.containsKey("Body") || data.containsKey("body"))
                body = data["Body"] ?: data["body"]

            sendNotification(title, body)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun sendNotification(
        notificationTitle: String?,
        notificationBody: String?,
    ) {
        val title = getFixedTitle(notificationTitle, notificationBody)
        val body = getFixedBody(notificationTitle, notificationBody)

        NotificationsManager.notify(this, title, body, generalId++)
    }

    private fun getFixedTitle(title: String?, body: String?): String {
        return if (title?.trim().isNullOrEmpty() || body?.trim().isNullOrEmpty())
            getString(R.string.app_name)
        else
            title.trim()
    }

    private fun getFixedBody(title: String?, body: String?): String {
        return if (body?.trim().isNullOrEmpty() && !title?.trim().isNullOrEmpty())
            title.trim()
        else
            body?.trim() ?: ""
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }
}