package com.langlabs.jbrfamily.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "jbr_family_settings"
)

data class AppSettings(
    val textScale: Float = 1.0f,
    val chatWallpaper: String = "dark_navy",
    val themeMode: String = "dark_default",
    val enterToSend: Boolean = true,
    val messagePreview: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val muteGroup: Boolean = false,
    val autoPopup: Boolean = true,
    val popupDurationSec: Int = 4,
    val popupPosition: String = "top",
    val autoSavePhoto: Boolean = false,
    val imageQuality: String = "BALANCED",
    val dataUsageMode: String = "normal",
    val autoDownloadMedia: Boolean = true,
    val voiceNoteQuality: String = "standard",
    val showOnline: Boolean = true,
    val showLastSeen: Boolean = true,
    val mediaControlStrict: Boolean = false,
    val privacyStrict: Boolean = false
)

private object SettingsKeys {
    val TEXT_SCALE = floatPreferencesKey("text_scale")
    val CHAT_WALLPAPER = stringPreferencesKey("chat_wallpaper")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val ENTER_TO_SEND = booleanPreferencesKey("enter_to_send")
    val MESSAGE_PREVIEW = booleanPreferencesKey("message_preview")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val MUTE_GROUP = booleanPreferencesKey("mute_group")
    val AUTO_POPUP = booleanPreferencesKey("auto_popup")
    val POPUP_DURATION_SEC = intPreferencesKey("popup_duration_sec")
    val POPUP_POSITION = stringPreferencesKey("popup_position")
    val AUTO_SAVE_PHOTO = booleanPreferencesKey("auto_save_photo")
    val IMAGE_QUALITY = stringPreferencesKey("image_quality")
    val DATA_USAGE_MODE = stringPreferencesKey("data_usage_mode")
    val AUTO_DOWNLOAD_MEDIA = booleanPreferencesKey("auto_download_media")
    val VOICE_NOTE_QUALITY = stringPreferencesKey("voice_note_quality")
    val SHOW_ONLINE = booleanPreferencesKey("show_online")
    val SHOW_LAST_SEEN = booleanPreferencesKey("show_last_seen")
    val MEDIA_CONTROL_STRICT = booleanPreferencesKey("media_control_strict")
    val PRIVACY_STRICT = booleanPreferencesKey("privacy_strict")
}

class SettingsRepository(
    private val context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val settingsFlow: Flow<AppSettings> = context.settingsStore.data.map { p ->
        AppSettings(
            textScale = p[SettingsKeys.TEXT_SCALE] ?: 1.0f,
            chatWallpaper = p[SettingsKeys.CHAT_WALLPAPER] ?: "dark_navy",
            themeMode = p[SettingsKeys.THEME_MODE] ?: "dark_default",
            enterToSend = p[SettingsKeys.ENTER_TO_SEND] ?: true,
            messagePreview = p[SettingsKeys.MESSAGE_PREVIEW] ?: true,
            notificationsEnabled = p[SettingsKeys.NOTIFICATIONS_ENABLED] ?: true,
            soundEnabled = p[SettingsKeys.SOUND_ENABLED] ?: true,
            vibrationEnabled = p[SettingsKeys.VIBRATION_ENABLED] ?: true,
            muteGroup = p[SettingsKeys.MUTE_GROUP] ?: false,
            autoPopup = p[SettingsKeys.AUTO_POPUP] ?: true,
            popupDurationSec = p[SettingsKeys.POPUP_DURATION_SEC] ?: 4,
            popupPosition = p[SettingsKeys.POPUP_POSITION] ?: "top",
            autoSavePhoto = p[SettingsKeys.AUTO_SAVE_PHOTO] ?: false,
            imageQuality = p[SettingsKeys.IMAGE_QUALITY] ?: "BALANCED",
            dataUsageMode = p[SettingsKeys.DATA_USAGE_MODE] ?: "normal",
            autoDownloadMedia = p[SettingsKeys.AUTO_DOWNLOAD_MEDIA] ?: true,
            voiceNoteQuality = p[SettingsKeys.VOICE_NOTE_QUALITY] ?: "standard",
            showOnline = p[SettingsKeys.SHOW_ONLINE] ?: true,
            showLastSeen = p[SettingsKeys.SHOW_LAST_SEEN] ?: true,
            mediaControlStrict = p[SettingsKeys.MEDIA_CONTROL_STRICT] ?: false,
            privacyStrict = p[SettingsKeys.PRIVACY_STRICT] ?: false
        )
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        var nextState = AppSettings()
        context.settingsStore.edit { p ->
            val current = AppSettings(
                textScale = p[SettingsKeys.TEXT_SCALE] ?: 1.0f,
                chatWallpaper = p[SettingsKeys.CHAT_WALLPAPER] ?: "dark_navy",
                themeMode = p[SettingsKeys.THEME_MODE] ?: "dark_default",
                enterToSend = p[SettingsKeys.ENTER_TO_SEND] ?: true,
                messagePreview = p[SettingsKeys.MESSAGE_PREVIEW] ?: true,
                notificationsEnabled = p[SettingsKeys.NOTIFICATIONS_ENABLED] ?: true,
                soundEnabled = p[SettingsKeys.SOUND_ENABLED] ?: true,
                vibrationEnabled = p[SettingsKeys.VIBRATION_ENABLED] ?: true,
                muteGroup = p[SettingsKeys.MUTE_GROUP] ?: false,
                autoPopup = p[SettingsKeys.AUTO_POPUP] ?: true,
                popupDurationSec = p[SettingsKeys.POPUP_DURATION_SEC] ?: 4,
                popupPosition = p[SettingsKeys.POPUP_POSITION] ?: "top",
                autoSavePhoto = p[SettingsKeys.AUTO_SAVE_PHOTO] ?: false,
                imageQuality = p[SettingsKeys.IMAGE_QUALITY] ?: "BALANCED",
                dataUsageMode = p[SettingsKeys.DATA_USAGE_MODE] ?: "normal",
                autoDownloadMedia = p[SettingsKeys.AUTO_DOWNLOAD_MEDIA] ?: true,
                voiceNoteQuality = p[SettingsKeys.VOICE_NOTE_QUALITY] ?: "standard",
                showOnline = p[SettingsKeys.SHOW_ONLINE] ?: true,
                showLastSeen = p[SettingsKeys.SHOW_LAST_SEEN] ?: true,
                mediaControlStrict = p[SettingsKeys.MEDIA_CONTROL_STRICT] ?: false,
                privacyStrict = p[SettingsKeys.PRIVACY_STRICT] ?: false
            )
            nextState = transform(current)
            p[SettingsKeys.TEXT_SCALE] = nextState.textScale
            p[SettingsKeys.CHAT_WALLPAPER] = nextState.chatWallpaper
            p[SettingsKeys.THEME_MODE] = nextState.themeMode
            p[SettingsKeys.ENTER_TO_SEND] = nextState.enterToSend
            p[SettingsKeys.MESSAGE_PREVIEW] = nextState.messagePreview
            p[SettingsKeys.NOTIFICATIONS_ENABLED] = nextState.notificationsEnabled
            p[SettingsKeys.SOUND_ENABLED] = nextState.soundEnabled
            p[SettingsKeys.VIBRATION_ENABLED] = nextState.vibrationEnabled
            p[SettingsKeys.MUTE_GROUP] = nextState.muteGroup
            p[SettingsKeys.AUTO_POPUP] = nextState.autoPopup
            p[SettingsKeys.POPUP_DURATION_SEC] = nextState.popupDurationSec
            p[SettingsKeys.POPUP_POSITION] = nextState.popupPosition
            p[SettingsKeys.AUTO_SAVE_PHOTO] = nextState.autoSavePhoto
            p[SettingsKeys.IMAGE_QUALITY] = nextState.imageQuality
            p[SettingsKeys.DATA_USAGE_MODE] = nextState.dataUsageMode
            p[SettingsKeys.AUTO_DOWNLOAD_MEDIA] = nextState.autoDownloadMedia
            p[SettingsKeys.VOICE_NOTE_QUALITY] = nextState.voiceNoteQuality
            p[SettingsKeys.SHOW_ONLINE] = nextState.showOnline
            p[SettingsKeys.SHOW_LAST_SEEN] = nextState.showLastSeen
            p[SettingsKeys.MEDIA_CONTROL_STRICT] = nextState.mediaControlStrict
            p[SettingsKeys.PRIVACY_STRICT] = nextState.privacyStrict
        }

        val uid = auth.currentUser?.uid ?: return
        runCatching {
            firestore.collection("users").document(uid).set(
                mapOf(
                    "online" to nextState.showOnline,
                    "showLastSeen" to nextState.showLastSeen,
                    "mutedGroups" to mapOf("jbr_main" to nextState.muteGroup)
                ),
                SetOptions.merge()
            ).await()
        }
    }
}
