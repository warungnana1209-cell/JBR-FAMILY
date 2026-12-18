package com.langlabs.jbrfamily.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.langlabs.jbrfamily.core.model.ChatMessage
import com.langlabs.jbrfamily.core.model.DeliveryStatus
import com.langlabs.jbrfamily.core.model.MessageType
import com.langlabs.jbrfamily.core.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChatRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun messagesCol(groupId: String) =
        firestore.collection("groups").document(groupId).collection("messages")

    fun observeLatestMessages(
        groupId: String,
        pageSize: Long = 30
    ): Flow<Result<List<ChatMessage>>> = callbackFlow {
        val registration = messagesCol(groupId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toChatMessage() }
                    .distinctBy { it.messageId }
                    .sortedBy { it.createdAt }
                trySend(Result.success(list))
            }
        awaitClose { registration.remove() }
    }

    suspend fun loadOlderMessages(
        groupId: String,
        oldestCreatedAt: Long,
        pageSize: Long = 30
    ): Result<List<ChatMessage>> = runCatching {
        val snap = messagesCol(groupId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .startAfter(oldestCreatedAt)
            .limit(pageSize)
            .get()
            .await()

        snap.documents
            .mapNotNull { it.toChatMessage() }
            .distinctBy { it.messageId }
            .sortedBy { it.createdAt }
    }

    fun observeMembers(groupId: String): Flow<List<UserProfile>> = callbackFlow {
        val reg = firestore.collection("users")
            .addSnapshotListener { snap, _ ->
                val members = snap?.documents.orEmpty().mapNotNull { doc ->
                    val uid = doc.getString("uid") ?: doc.id
                    val name = doc.getString("username") ?: return@mapNotNull null
                    UserProfile(
                        uid = uid,
                        username = name,
                        photoUrl = doc.getString("photoUrl"),
                        online = doc.getBoolean("online") ?: false,
                        lastSeen = doc.getLong("lastSeen") ?: 0L
                    )
                }
                trySend(members)
            }
        awaitClose { reg.remove() }
    }

    fun observeTypingUsers(groupId: String, selfUid: String): Flow<List<String>> = callbackFlow {
        val reg = firestore.collection("groups")
            .document(groupId)
            .collection("typing")
            .addSnapshotListener { snap, _ ->
                val now = System.currentTimeMillis()
                val names = snap?.documents.orEmpty()
                    .filter { it.id != selfUid }
                    .filter { (it.getLong("updatedAt") ?: 0L) > now - 6_000L }
                    .mapNotNull { it.getString("username") }
                trySend(names)
            }
        awaitClose { reg.remove() }
    }

    suspend fun setTyping(groupId: String, uid: String, username: String, isTyping: Boolean) {
        runCatching {
            val ref = firestore.collection("groups")
                .document(groupId)
                .collection("typing")
                .document(uid)
            if (isTyping) {
                ref.set(
                    mapOf(
                        "uid" to uid,
                        "username" to username,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            } else {
                ref.delete().await()
            }
        }
    }

    suspend fun sendTextMessage(
        groupId: String,
        senderId: String,
        senderName: String,
        text: String,
        replyTo: String? = null,
        mentions: List<String> = emptyList(),
        existingMessageId: String? = null
    ): Result<ChatMessage> {
        val messageId = existingMessageId ?: UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val localMsg = ChatMessage(
            messageId = messageId,
            senderId = senderId,
            senderName = senderName,
            type = MessageType.TEXT,
            text = text.trim(),
            createdAt = now,
            replyTo = replyTo,
            mentions = mentions,
            deliveryStatus = DeliveryStatus.SENDING
        )
        return runCatching {
            val payload = mapOf(
                "messageId" to messageId,
                "senderId" to senderId,
                "senderName" to senderName,
                "type" to MessageType.TEXT.wireValue,
                "text" to text.trim(),
                "createdAt" to now,
                "serverCreatedAt" to FieldValue.serverTimestamp(),
                "replyTo" to replyTo,
                "mentions" to mentions,
                "viewOnce" to false,
                "viewedBy" to emptyList<String>()
            )
            messagesCol(groupId).document(messageId).set(payload).await()
            localMsg.copy(deliveryStatus = DeliveryStatus.SENT)
        }
    }

    suspend fun deleteOwnMessage(groupId: String, messageId: String): Result<Unit> = runCatching {
        messagesCol(groupId).document(messageId).delete().await()
    }
}

private fun DocumentSnapshot.toChatMessage(): ChatMessage? {
    val id = getString("messageId") ?: this.id
    val senderId = getString("senderId") ?: return null
    val senderName = getString("senderName") ?: "Member"
    val type = MessageType.fromWire(getString("type"))
    val text = getString("text").orEmpty()
    val createdAt = getLong("createdAt") ?: 0L
    val replyTo = getString("replyTo")
    @Suppress("UNCHECKED_CAST")
    val mentions = (get("mentions") as? List<String>).orEmpty()
    val viewOnce = getBoolean("viewOnce") ?: false
    @Suppress("UNCHECKED_CAST")
    val viewedBy = (get("viewedBy") as? List<String>).orEmpty()

    return ChatMessage(
        messageId = id,
        senderId = senderId,
        senderName = senderName,
        type = type,
        text = text,
        mediaUrl = getString("mediaUrl"),
        mediaDurationMs = getLong("mediaDurationMs") ?: 0L,
        createdAt = createdAt,
        replyTo = replyTo,
        mentions = mentions,
        viewOnce = viewOnce,
        viewedBy = viewedBy,
        deliveryStatus = DeliveryStatus.SENT
    )
}
