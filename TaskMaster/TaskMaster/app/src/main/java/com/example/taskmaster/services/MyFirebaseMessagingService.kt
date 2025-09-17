package com.example.taskmaster.services


import android.util.Log
import com.example.taskmaster.utils.FcmTokenManager
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    /**
     * Called when a new token for the device is generated.
     * This happens on first app install, when tokens are refreshed, etc.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "A new token was generated: $token")
        // Delegate the logic to our central manager
        FcmTokenManager.onNewToken(token)
    }

    /**
     * Called when a message is received while the app is in the foreground.
     * We can use this to show an in-app notification if we want.
     */
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "Message received: ${message.notification?.title}")
        // Handle foreground messages here if needed
    }

    companion object {
        fun sendTokenToFirestore(token: String?, userId: String?) {
            if (token == null || userId == null) {
                Log.w("FCM_SEND", "Cannot save token, token or userId is null.")
                return
            }

            val tokenInfo = mapOf(
                "userId" to userId,
                "token" to token,
                "timestamp" to System.currentTimeMillis()
            )

            Firebase.firestore.collection("fcmTokens")
                .document(token)
                .set(tokenInfo)
                .addOnSuccessListener { Log.d("FCM_SEND", "Token successfully saved for user: $userId") }
                .addOnFailureListener { e -> Log.w("FCM_SEND", "Error saving token", e) }
        }
    }
}