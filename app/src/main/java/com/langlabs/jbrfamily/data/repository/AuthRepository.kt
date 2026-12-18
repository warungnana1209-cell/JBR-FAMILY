package com.langlabs.jbrfamily.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.langlabs.jbrfamily.core.model.MemberRole
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun currentUid(): String? = auth.currentUser?.uid

    fun generateMemberCode(uid: String): String {
        val clean = uid.uppercase().filter { it.isLetterOrDigit() }
        val tail = clean.takeLast(6).padStart(6, '0')
        return "JBR-$tail"
    }

    suspend fun ensureAnonymousSession(): Result<String> = runCatching {
        val existing = auth.currentUser
        if (existing != null) {
            existing.uid
        } else {
            val result = auth.signInAnonymously().await()
            result.user?.uid ?: error("Gagal membuat sesi anonim Firebase")
        }
    }

    suspend fun registerOrUpdateUsername(
        uid: String,
        username: String,
        photoUrl: String? = null
    ): Result<String> = runCatching {
        val trimmed = username.trim()
        require(trimmed.length in 2..24) { "Nama tampilan harus 2–24 karakter" }

        val memberCode = generateMemberCode(uid)
        val userDoc = mutableMapOf<String, Any>(
            "uid" to uid,
            "memberCode" to memberCode,
            "username" to trimmed,
            "role" to MemberRole.MEMBER.wireValue,
            "online" to true,
            "lastSeen" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (!photoUrl.isNullOrBlank()) {
            userDoc["photoUrl"] = photoUrl
        }

        firestore.collection("users")
            .document(uid)
            .set(userDoc, SetOptions.merge())
            .await()

        memberCode
    }

    suspend fun setOnlineStatus(uid: String, online: Boolean) {
        runCatching {
            firestore.collection("users")
                .document(uid)
                .set(
                    mapOf(
                        "online" to online,
                        "lastSeen" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        }
    }
}
