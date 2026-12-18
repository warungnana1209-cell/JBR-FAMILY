package com.langlabs.jbrfamily.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val SETUP_USERNAME = "setup_username"

    const val CHAT = "chat"
    const val MEMBERS = "members"
    const val SETTINGS = "settings"

    const val MEMBER_PROFILE = "member_profile/{uid}"
    const val IMAGE_VIEWER = "image_viewer"
    const val VOICE_PLAYER = "voice_player"
    const val ABOUT = "about"

    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_MEMBERS = "admin_members"
    const val ADMIN_MODERATION = "admin_moderation"
    const val ADMIN_LOGS = "admin_logs"

    fun memberProfile(uid: String) = "member_profile/$uid"
}
