package com.osman.scanner

import android.app.Application
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QrApp : Application() {

    override fun onCreate() {
        super.onCreate()

        Firebase.messaging.subscribeToTopic(packageName)
            .addOnSuccessListener {
                Log.d("FCM", "Subscribed to \"${packageName}\" topic")
            }
            .addOnFailureListener { e ->
                Log.e("FCM", "Error subscribing to \"${packageName}\" topic", e)
            }
    }
}