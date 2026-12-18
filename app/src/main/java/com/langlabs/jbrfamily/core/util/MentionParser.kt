package com.langlabs.jbrfamily.core.util

import com.langlabs.jbrfamily.core.model.UserProfile

object MentionParser {
    private val mentionRegex = Regex("""@([A-Za-z0-9_.-]{2,24})""")

    fun extractValidMentionUids(
        text: String,
        members: List<UserProfile>,
        maxMentions: Int = 5
    ): List<String> {
        val byName = members.associateBy { it.username.lowercase() }
        return mentionRegex.findAll(text).toList()
            .mapNotNull { match -> byName[match.groupValues[1].lowercase()]?.uid }
            .distinct()
            .take(maxMentions).toList()
    }

    fun activeMentionQuery(text: String): String? {
        val lastToken = text.substringAfterLast(' ')
        if (!lastToken.startsWith("@") || lastToken.length == 1) return null
        return lastToken.removePrefix("@").lowercase()
    }
}
