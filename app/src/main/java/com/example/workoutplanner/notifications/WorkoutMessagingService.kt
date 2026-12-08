package com.example.workoutplanner.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class WorkoutMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title ?: "Workout Planner"
        val body = remoteMessage.notification?.body ?: "Новое уведомление о тренировке!"
        NotificationHelper.showNotification(
            context = applicationContext,
            title = title,
            message = body,
            id = System.currentTimeMillis().toInt()
        )
    }
}
