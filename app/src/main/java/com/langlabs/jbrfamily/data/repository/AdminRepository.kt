package com.langlabs.jbrfamily.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class AdminStats(
    val totalMembers: Int = 0,
    val onlineMembers: Int = 0,
    val totalMessagesSampled: Int = 0
)

data class AdminMemberItem(
    val uid: String = "",
    val username: String = "",
    val role: String = "member",
    val online: Boolean = false,
    val banned: Boolean = false,
    val muted: Boolean = false
)

data class AdminLogItem(
    val logId: String = "",
    val adminId: String = "",
    val action: String = "",
    val targetId: String = "",
    val createdAt: Long = 0L
)

class AdminRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private suspend fun requireAdminUid(): String {
        val user = auth.currentUser ?: error("Sesi tidak aktif.")
        val token = user.getIdToken(true).await()
        if (token.claims["admin"] != true) {
            error("Akses ditolak: bukan admin terverifikasi.")
        }
        return user.uid
    }

    private suspend fun writeAuditLog(adminId: String, action: String, targetId: String) {
        firestore.collection("adminLogs").add(
            mapOf(
                "adminId" to adminId,
                "action" to action,
                "targetId" to targetId,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    fun observeMembers(): Flow<List<AdminMemberItem>> = callbackFlow {
        val reg = firestore.collection("users")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents.orEmpty().map { doc ->
                    AdminMemberItem(
                        uid = doc.getString("uid") ?: doc.id,
                        username = doc.getString("username") ?: "Member",
                        role = doc.getString("role") ?: "member",
                        online = doc.getBoolean("online") ?: false,
                        banned = doc.getBoolean("banned") ?: false,
                        muted = doc.getBoolean("muted") ?: false
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAuditLogs(limitCount: Long = 50): Flow<List<AdminLogItem>> = callbackFlow {
        val reg = firestore.collection("adminLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limitCount)
            .addSnapshotListener { snap, _ ->
                val logs = snap?.documents.orEmpty().map { doc ->
                    AdminLogItem(
                        logId = doc.id,
                        adminId = doc.getString("adminId").orEmpty(),
                        action = doc.getString("action").orEmpty(),
                        targetId = doc.getString("targetId").orEmpty(),
                        createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                }
                trySend(logs)
            }
        awaitClose { reg.remove() }
    }

    suspend fun fetchStats(groupId: String = "jbr_main"): Result<AdminStats> = runCatching {
        val usersSnap = firestore.collection("users").get().await()
        val onlineCount = usersSnap.documents.count { it.getBoolean("online") == true }
        val msgsSnap = firestore.collection("groups")
            .document(groupId)
            .collection("messages")
            .limit(500)
            .get()
            .await()

        AdminStats(
            totalMembers = usersSnap.size(),
            onlineMembers = onlineCount,
            totalMessagesSampled = msgsSnap.size()
        )
    }

    suspend fun updateMemberName(uid: String, newName: String): Result<Unit> = runCatching {
        val adminUid = requireAdminUid()
        val clean = newName.trim()
        require(clean.length in 2..24) { "Nama tidak valid." }

        firestore.collection("users").document(uid)
            .set(mapOf("username" to clean), SetOptions.merge())
            .await()
        writeAuditLog(adminUid, "UPDATE_MEMBER_NAME", uid)
    }

    suspend fun setMemberMuted(uid: String, muted: Boolean): Result<Unit> = runCatching {
        val adminUid = requireAdminUid()
        firestore.collection("users").document(uid)
            .set(mapOf("muted" to muted), SetOptions.merge())
            .await()
        writeAuditLog(adminUid, if (muted) "MUTE_MEMBER" else "UNMUTE_MEMBER", uid)
    }

    suspend fun setMemberBanned(uid: String, banned: Boolean): Result<Unit> = runCatching {
        val adminUid = requireAdminUid()
        firestore.collection("users").document(uid)
            .set(mapOf("banned" to banned), SetOptions.merge())
            .await()
        writeAuditLog(adminUid, if (banned) "BAN_MEMBER" else "UNBAN_MEMBER", uid)
    }

    suspend fun deleteMessage(groupId: String, messageId: String): Result<Unit> = runCatching {
        val adminUid = requireAdminUid()
        firestore.collection("groups")
            .document(groupId)
            .collection("messages")
            .document(messageId)
            .delete()
            .await()
        writeAuditLog(adminUid, "DELETE_MESSAGE", messageId)
    }

    suspend fun publishAnnouncement(groupId: String, announcementText: String): Result<Unit> = runCatching {
        val adminUid = requireAdminUid()
        val clean = announcementText.trim()
        require(clean.isNotEmpty()) { "Pengumuman tidak boleh kosong." }

        firestore.collection("groups").document(groupId)
            .set(
                mapOf(
                    "announcement" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            .await()

        val msgId = UUID.randomUUID().toString()
        firestore.collection("groups")
            .document(groupId)
            .collection("messages")
            .document(msgId)
            .set(
                mapOf(
                    "messageId" to msgId,
                    "senderId" to adminUid,
                    "senderName" to "Admin JBR",
                    "type" to "system",
                    "text" to "PENGUMUMAN: $clean",
                    "createdAt" to System.currentTimeMillis(),
                    "serverCreatedAt" to FieldValue.serverTimestamp(),
                    "viewOnce" to false,
                    "viewedBy" to emptyList<String>()
                )
            )
            .await()

        writeAuditLog(adminUid, "PUBLISH_ANNOUNCEMENT", groupId)
    }
}
