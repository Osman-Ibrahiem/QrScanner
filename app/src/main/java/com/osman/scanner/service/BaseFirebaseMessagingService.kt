package com.osman.scanner.service

import android.app.ActivityManager
import android.app.ActivityManager.RunningAppProcessInfo
import android.app.KeyguardManager
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.common.util.PlatformVersion
import com.google.firebase.messaging.Constants
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.MessagingAnalytics
import com.google.firebase.messaging.NotificationParams
import com.google.firebase.messaging.RemoteMessage
import java.util.ArrayDeque
import java.util.Queue

open class BaseFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        const val TAG: String = "BaseFMS"

        const val ACTION_REMOTE_INTENT: String = "com.google.android.c2dm.intent.RECEIVE"

        /**
         * Action for Firebase Cloud Messaging direct boot message intents.
         *
         * @hide
         */
        const val ACTION_DIRECT_BOOT_REMOTE_INTENT: String =
            "com.google.firebase.messaging.RECEIVE_DIRECT_BOOT"

        const val ACTION_NEW_TOKEN: String = "com.google.firebase.messaging.NEW_TOKEN"
        const val EXTRA_TOKEN: String = "token"

        private const val RECENTLY_RECEIVED_MESSAGE_IDS_MAX_SIZE: Int = 10

        /**
         * Last N message IDs that have been received by this app to prevent duplicate messages.
         *
         *
         * This is small enough that it can be kept static to survive service restarts.
         */
        private val recentlyReceivedMessageIds: Queue<String> =
            ArrayDeque<String>(RECENTLY_RECEIVED_MESSAGE_IDS_MAX_SIZE)
    }

    override fun handleIntent(intent: Intent?) {
        //custom intent handler
//        super.handleIntent(intent)

        val action = intent?.action
        log("intent action received: ${intent?.action}")

        // Using if/else here instead of a switch to reduce code size
        if (ACTION_REMOTE_INTENT == action || ACTION_DIRECT_BOOT_REMOTE_INTENT == action) {
            handleMessageIntent(intent)
        } else if (ACTION_NEW_TOKEN == action) {
            val newToken = intent.getStringExtra(EXTRA_TOKEN)
            if (!newToken.isNullOrEmpty()) {
                onNewToken(newToken)
            } else {
                log("NewToken intent action: ${intent.action} but token is missing")
            }
        } else {
            log("Unknown intent action: ${intent?.action}")
        }
    }

    private fun handleMessageIntent(intent: Intent?) {
        val messageId = getMessageId(intent)
        if (messageId.isNullOrEmpty()) {
            log("Received message with empty msgId")
            return
        }
        if (!alreadyReceivedMessage(messageId)) {
            passMessageIntentToSdk(intent, messageId)
        }
    }

    @Suppress("DEPRECATION")
    private fun passMessageIntentToSdk(intent: Intent?, messageId: String) {
        val messageType = intent?.getStringExtra(Constants.MessagePayloadKeys.MESSAGE_TYPE)
            ?: Constants.MessageTypes.MESSAGE
        when (messageType) {
            Constants.MessageTypes.MESSAGE -> {
                MessagingAnalytics.logNotificationReceived(intent)

                dispatchMessage(intent)
            }

            Constants.MessageTypes.DELETED -> {
                onDeletedMessages()
            }

            Constants.MessageTypes.SEND_EVENT -> {
                onMessageSent(messageId)
            }

            Constants.MessageTypes.SEND_ERROR -> {
                val errorMessage = intent?.getStringExtra(Constants.IPC_BUNDLE_KEY_SEND_ERROR)
                onSendError(messageId, Exception(errorMessage))
            }

            else -> {
                log("Received message with unknown type: $messageType")
            }
        }
    }

    /** Dispatch a message to the app's onMessageReceived method, or show a notification  */
    private fun dispatchMessage(intent: Intent?) {
        val data = intent?.extras ?: Bundle()
        // First remove any parameters that shouldn't be passed to the app
        // * The wakelock ID set by the WakefulBroadcastReceiver
        data.remove("androidx.content.wakelockid")
        if (NotificationParams.isNotification(data) && isAppForeground()) {

            // App is in the foreground, log and pass through to onMessageReceived below
            if (MessagingAnalytics.shouldUploadScionMetrics(intent)) {
                MessagingAnalytics.logNotificationForeground(intent)
            }
        }
        onMessageReceived(RemoteMessage(data))
    }

    private fun alreadyReceivedMessage(messageId: String?): Boolean {
        if (messageId.isNullOrEmpty()) {
            return false
        }
        if (recentlyReceivedMessageIds.contains(messageId)) {
            log("Received duplicate message: $messageId")
            return true
        }
        // Add this message ID to the queue
        if (recentlyReceivedMessageIds.size >= RECENTLY_RECEIVED_MESSAGE_IDS_MAX_SIZE) {
            recentlyReceivedMessageIds.remove()
        }
        recentlyReceivedMessageIds.add(messageId)
        return false
    }

    private fun isAppForeground(): Boolean {
        val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
        @Suppress("DEPRECATION")
        if (keyguardManager.inKeyguardRestrictedInputMode()) {
            return false // Screen is off or lock screen is showing
        }

        // Screen is on and unlocked, now check if the process is in the foreground
        if (!PlatformVersion.isAtLeastLollipop()) {
            // Before L the process has IMPORTANCE_FOREGROUND while it executes BroadcastReceivers.
            // As soon as the service is started the BroadcastReceiver should stop.
            // UNFORTUNATELY the system might not have had the time to downgrade the process
            // (this is happening consistently in JellyBean).
            // With SystemClock.sleep(10) we tell the system to give a little bit more of CPU
            // to the main thread (this code is executing on a secondary thread) allowing the
            // BroadcastReceiver to exit the onReceive() method and downgrade the process priority.
            SystemClock.sleep(10)
        }
        val pid = Process.myPid()
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val appProcesses = am.runningAppProcesses
        appProcesses?.forEach { process ->
            if (process.pid == pid) {
                return process.importance == RunningAppProcessInfo.IMPORTANCE_FOREGROUND
            }
        }
        return false
    }

    private fun getMessageId(intent: Intent?): String? {
        return intent?.getStringExtra(Constants.MessagePayloadKeys.MSGID)
            ?: intent?.getStringExtra(Constants.MessagePayloadKeys.MSGID_SERVER)
    }

    private fun log(message: String, throwable: Throwable? = null) {
        Log.d(TAG, message, throwable)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }
}