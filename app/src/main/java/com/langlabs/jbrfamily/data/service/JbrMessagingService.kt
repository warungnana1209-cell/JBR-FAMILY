package com.langlabs.jbrfamily.data.service

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.langlabs.jbrfamily.JbrFamilyApp
import com.langlabs.jbrfamily.MainActivity
import com.langlabs.jbrfamily.core.util.NotificationStateTracker

class JbrMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val groupId = message.data["groupId"] ?: "jbr_main"
        val senderName = message.data["senderName"]
            ?: message.notification?.title
            ?: "Member"
        val type = message.data["type"] ?: "text"
        val body = when (type) {
            "image" -> "Mengirim foto"
            "voice" -> "Mengirim voice note"
            "view_once" -> "Foto sekali lihat"
            else -> message.data["preview"]
                ?: message.notification?.body
                ?: "Pesan baru di JBR Family"
        }

        // Hindari notifikasi ganda ketika layar chat grup ini sedang aktif di foreground
        if (NotificationStateTracker.isChatForeground.get() &&
            NotificationStateTracker.activeGroupId == groupId
        ) {
            return
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("target_group_id", groupId)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            groupId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val groupKey = "jbr_group_$groupId"
        val notification = NotificationCompat.Builder(this, JbrFamilyApp.CHANNEL_MESSAGES)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("$senderName • JBR Family")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setGroup(groupKey)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(this)
                .notify(message.data["messageId"]?.hashCode() ?: System.currentTimeMillis().toInt(), notification)
        }
    }
}
