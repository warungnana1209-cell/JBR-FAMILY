package com.langlabs.jbrfamily.core.model

enum class MemberRole(val wireValue: String) {
    MEMBER("member"),
    ADMIN("admin");

    companion object {
        fun fromWire(value: String?): MemberRole =
            entries.firstOrNull { it.wireValue == value } ?: MEMBER
    }
}

enum class MessageType(val wireValue: String) {
    TEXT("text"),
    IMAGE("image"),
    VOICE("voice"),
    VIEW_ONCE("view_once"),
    SYSTEM("system");

    companion object {
        fun fromWire(value: String?): MessageType =
            entries.firstOrNull { it.wireValue == value } ?: TEXT
    }
}

enum class DeliveryStatus {
    SENDING,
    SENT,
    FAILED
}

data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val photoUrl: String? = null,
    val role: MemberRole = MemberRole.MEMBER,
    val online: Boolean = false,
    val lastSeen: Long = 0L,
    val createdAt: Long = 0L,
    val showOnlineStatus: Boolean = true,
    val showLastSeen: Boolean = true
)

data class ChatMessage(
    val messageId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: MessageType = MessageType.TEXT,
    val text: String = "",
    val mediaUrl: String? = null,
    val mediaDurationMs: Long = 0L,
    val createdAt: Long = 0L,
    val replyTo: String? = null,
    val mentions: List<String> = emptyList(),
    val viewOnce: Boolean = false,
    val viewedBy: List<String> = emptyList(),
    val deliveryStatus: DeliveryStatus = DeliveryStatus.SENT
)
