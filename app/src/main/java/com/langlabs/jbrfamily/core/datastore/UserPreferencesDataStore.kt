package com.langlabs.jbrfamily.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jbr_family_prefs"
)

object PrefKeys {
    val USERNAME = stringPreferencesKey("username")
    val PHOTO_URL = stringPreferencesKey("photo_url")
    val MEMBER_CODE = stringPreferencesKey("member_code")
    val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    val SHOW_ONLINE = booleanPreferencesKey("show_online")
    val SHOW_LAST_SEEN = booleanPreferencesKey("show_last_seen")
    val AUTO_SAVE_PHOTO = booleanPreferencesKey("auto_save_photo")
    val MUTE_GROUP = booleanPreferencesKey("mute_group")
}

class UserPreferencesDataStore(private val context: Context) {

    val usernameFlow: Flow<String> = context.dataStore.data.map { it[PrefKeys.USERNAME].orEmpty() }
    val photoUrlFlow: Flow<String> = context.dataStore.data.map { it[PrefKeys.PHOTO_URL].orEmpty() }
    val memberCodeFlow: Flow<String> = context.dataStore.data.map { it[PrefKeys.MEMBER_CODE].orEmpty() }
    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map { it[PrefKeys.ONBOARDING_DONE] ?: false }

    suspend fun saveProfile(
        username: String,
        memberCode: String,
        photoUrl: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.USERNAME] = username.trim()
            prefs[PrefKeys.MEMBER_CODE] = memberCode
            if (photoUrl != null) {
                prefs[PrefKeys.PHOTO_URL] = photoUrl
            }
            prefs[PrefKeys.ONBOARDING_DONE] = true
        }
    }

    suspend fun resetIdentityPrefs() {
        context.dataStore.edit { prefs ->
            prefs.remove(PrefKeys.USERNAME)
            prefs.remove(PrefKeys.PHOTO_URL)
            prefs.remove(PrefKeys.MEMBER_CODE)
            prefs[PrefKeys.ONBOARDING_DONE] = false
        }
    }
}
