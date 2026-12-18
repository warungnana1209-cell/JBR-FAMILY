package com.langlabs.jbrfamily.core.util

import java.util.concurrent.atomic.AtomicBoolean

object NotificationStateTracker {
    val isChatForeground = AtomicBoolean(false)
    @Volatile
    var activeGroupId: String? = null
}
