package com.simpleq.notification

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class SimpleQFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        // FCM messages from Cloud Functions or Firebase console are handled here.
        // For v1 we rely on local AlarmManager notifications; this is wired up for future use.
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // If needed, send the token to your backend or store in Firestore:
        // Firebase.auth.currentUser?.uid?.let { uid ->
        //     Firebase.firestore.collection("users").document(uid)
        //         .update("fcmToken", token)
        // }
    }
}
