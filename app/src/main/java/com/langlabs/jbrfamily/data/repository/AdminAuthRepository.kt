package com.langlabs.jbrfamily.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class AdminSessionState(
    val isVerifiedAdmin: Boolean = false,
    val adminUid: String? = null,
    val failedAttempts: Int = 0,
    val lockedUntilMillis: Long = 0L
)

class AdminAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private var failedAttempts = 0
    private var lockedUntilMillis = 0L

    fun currentLockRemainingSec(): Long {
        val diff = lockedUntilMillis - System.currentTimeMillis()
        return if (diff > 0L) (diff / 1000L) + 1L else 0L
    }

    suspend fun verifyCurrentTokenAdminClaim(forceRefresh: Boolean = true): Result<Boolean> = runCatching {
        val user = auth.currentUser ?: return@runCatching false
        val tokenResult = user.getIdToken(forceRefresh).await()
        val isAdmin = tokenResult.claims["admin"] == true
        if (isAdmin) {
            firestore.collection("users")
                .document(user.uid)
                .update("role", "admin")
                .await()
        }
        isAdmin
    }

    suspend fun signInAdmin(email: String, password: String): Result<AdminSessionState> {
        val now = System.currentTimeMillis()
        if (now < lockedUntilMillis) {
            val waitSec = ((lockedUntilMillis - now) / 1000L) + 1L
            return Result.failure(
                IllegalStateException("Terlalu banyak percobaan gagal. Coba lagi dalam $waitSec detik.")
            )
        }

        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email dan password admin wajib diisi."))
        }

        return runCatching {
            val result = auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val uid = result.user?.uid ?: error("Akun admin tidak ditemukan.")
            val token = result.user!!.getIdToken(true).await()
            val isAdmin = token.claims["admin"] == true

            if (!isAdmin) {
                // Jangan biarkan akun non-admin memegang akses dashboard
                auth.signInAnonymously().await()
                registerFailedAttempt()
                error("Akun tidak memiliki hak admin terverifikasi di server.")
            }

            failedAttempts = 0
            lockedUntilMillis = 0L

            runCatching {
                firestore.collection("adminLogs").add(
                    mapOf(
                        "adminId" to uid,
                        "action" to "ADMIN_LOGIN",
                        "targetId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            AdminSessionState(
                isVerifiedAdmin = true,
                adminUid = uid,
                failedAttempts = 0,
                lockedUntilMillis = 0L
            )
        }.onFailure {
            registerFailedAttempt()
        }
    }

    private fun registerFailedAttempt() {
        failedAttempts += 1
        if (failedAttempts >= 3) {
            val backoffSec = (failedAttempts - 2) * 30L
            lockedUntilMillis = System.currentTimeMillis() + (backoffSec.coerceAtMost(300L) * 1000L)
        }
    }

    suspend fun logoutAdmin(): Result<Unit> = runCatching {
        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            runCatching {
                firestore.collection("adminLogs").add(
                    mapOf(
                        "adminId" to currentUid,
                        "action" to "ADMIN_LOGOUT",
                        "targetId" to currentUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        auth.signOut()
        auth.signInAnonymously().await()
    }
}
