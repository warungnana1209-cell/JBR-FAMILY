package com.langlabs.jbrfamily

import com.langlabs.jbrfamily.core.model.UserProfile
import com.langlabs.jbrfamily.core.util.MentionParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MentionParserTest {

    private val sampleMembers = listOf(
        UserProfile(uid = "u1", username = "Galang"),
        UserProfile(uid = "u2", username = "AdminJBR"),
        UserProfile(uid = "u3", username = "Rizky")
    )

    @Test
    fun extractValidMentionUids_matchesCaseInsensitiveAndDeduplicates() {
        val result = MentionParser.extractValidMentionUids(
            text = "Halo @galang dan @GALANG serta @adminjbr dan @tidakada",
            members = sampleMembers
        )
        assertEquals(listOf("u1", "u2"), result)
    }

    @Test
    fun activeMentionQuery_detectsCurrentToken() {
        assertEquals("ga", MentionParser.activeMentionQuery("Halo @ga"))
        assertNull(MentionParser.activeMentionQuery("Halo dunia"))
        assertNull(MentionParser.activeMentionQuery("Halo @"))
    }
}
