package com.example.taskmaster.utils

import com.google.firebase.auth.FirebaseAuth
import android.util.Log
import com.example.taskmaster.services.MyFirebaseMessagingService
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.ktx.messaging
object FcmTokenManager {

    private var currentToken: String? = null
    private val auth = FirebaseAuth.getInstance() // Use one consistent instance

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            // A user has just signed IN.
            Log.d("FCM_MANAGER", "User signed in: ${user.uid}. Checking for pending FCM token.")
            currentToken?.let {
                // We have a user AND a token. Save it now with the confirmed user ID.
                MyFirebaseMessagingService.sendTokenToFirestore(it, user.uid)
            }
        } else {
            Log.d("FCM_MANAGER", "User signed out.")
        }
    }

    fun initialize() {
        auth.addAuthStateListener(authStateListener)

        Firebase.messaging.token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d("FCM_MANAGER", "FCM token fetched successfully.")
                currentToken = token

                // If a user is ALREADY logged in when we get the token, save it.
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    MyFirebaseMessagingService.sendTokenToFirestore(token, currentUser.uid)
                }
            } else {
                Log.w("FCM_MANAGER", "Fetching FCM registration token failed", task.exception)
            }
        }
    }

    fun onNewToken(token: String) {
        currentToken = token
        // If a user is already logged in, update the token immediately.
        val currentUser = auth.currentUser
        if (currentUser != null) {
            MyFirebaseMessagingService.sendTokenToFirestore(token, currentUser.uid)
        }
    }
}