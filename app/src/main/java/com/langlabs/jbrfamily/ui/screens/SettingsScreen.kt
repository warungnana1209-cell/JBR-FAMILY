package com.langlabs.jbrfamily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.langlabs.jbrfamily.data.repository.AppSettings
import com.langlabs.jbrfamily.ui.theme.JbrBackground
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrErrorRed
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary

@Composable
fun SettingsScreen(
    uid: String,
    memberCode: String,
    username: String,
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onChangeUsernameClick: () -> Unit,
    onChangePhotoClick: () -> Unit,
    onResetIdentityClick: () -> Unit,
    onOpenAboutClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(JbrBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsSectionCard(title = "PROFILE") {
                Text("Nama: $username ($memberCode)", color = JbrTextPrimary, fontSize = 14.sp)
                Text("UID Anonim: ${uid.ifBlank { "-" }}", color = JbrTextSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onChangeUsernameClick) {
                        Text("Ubah Nama", color = JbrPrimaryBlue)
                    }
                    TextButton(onClick = onChangePhotoClick) {
                        Text("Ubah Foto Profil", color = JbrPrimaryBlue)
                    }
                }
            }
        }

        item {
            SettingsSectionCard(title = "CHAT") {
                SwitchRow("Enter untuk mengirim", settings.enterToSend) { v ->
                    onUpdateSettings { it.copy(enterToSend = v) }
                }
                SwitchRow("Preview pesan", settings.messagePreview) { v ->
                    onUpdateSettings { it.copy(messagePreview = v) }
                }
                Text("Ukuran teks: ${"%.1f".format(settings.textScale)}x", color = JbrTextSecondary, fontSize = 12.sp)
                Text("Wallpaper: ${settings.chatWallpaper} • Tema: ${settings.themeMode}", color = JbrTextSecondary, fontSize = 12.sp)
            }
        }

        item {
            SettingsSectionCard(title = "NOTIFICATION") {
                SwitchRow("Aktifkan notifikasi", settings.notificationsEnabled) { v ->
                    onUpdateSettings { it.copy(notificationsEnabled = v) }
                }
                SwitchRow("Suara", settings.soundEnabled) { v ->
                    onUpdateSettings { it.copy(soundEnabled = v) }
                }
                SwitchRow("Getar", settings.vibrationEnabled) { v ->
                    onUpdateSettings { it.copy(vibrationEnabled = v) }
                }
                SwitchRow("Mute grup JBR Family", settings.muteGroup) { v ->
                    onUpdateSettings { it.copy(muteGroup = v) }
                }
                SwitchRow("Auto popup pesan masuk", settings.autoPopup) { v ->
                    onUpdateSettings { it.copy(autoPopup = v) }
                }
                Text(
                    "Popup: ${settings.popupDurationSec} detik • Posisi: ${settings.popupPosition}",
                    color = JbrTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        item {
            SettingsSectionCard(title = "MEDIA") {
                SwitchRow("Auto Save foto ke galeri", settings.autoSavePhoto) { v ->
                    onUpdateSettings { it.copy(autoSavePhoto = v) }
                }
                SwitchRow("Unduh media otomatis", settings.autoDownloadMedia) { v ->
                    onUpdateSettings { it.copy(autoDownloadMedia = v) }
                }
                Text(
                    "Kualitas: ${settings.imageQuality} • Data: ${settings.dataUsageMode} • VN: ${settings.voiceNoteQuality}",
                    color = JbrTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        item {
            SettingsSectionCard(title = "PRIVACY") {
                SwitchRow("Tampilkan status online", settings.showOnline) { v ->
                    onUpdateSettings { it.copy(showOnline = v) }
                }
                SwitchRow("Tampilkan last seen", settings.showLastSeen) { v ->
                    onUpdateSettings { it.copy(showLastSeen = v) }
                }
                SwitchRow("Kontrol media ketat", settings.mediaControlStrict) { v ->
                    onUpdateSettings { it.copy(mediaControlStrict = v) }
                }
                SwitchRow("Privasi ketat", settings.privacyStrict) { v ->
                    onUpdateSettings { it.copy(privacyStrict = v) }
                }
            }
        }

        item {
            SettingsSectionCard(title = "APPLICATION") {
                Text("JBR Family v1.0.0 • Developer: LangLabs", color = JbrTextPrimary, fontSize = 13.sp)
                TextButton(onClick = onOpenAboutClick) {
                    Text("Informasi Aplikasi & Kebijakan Privasi", color = JbrPrimaryBlue)
                }
                Button(
                    onClick = onResetIdentityClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = JbrErrorRed)
                ) {
                    Text("Reset Identitas Anonim", color = JbrTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(JbrCard)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = JbrPrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = JbrTextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = JbrTextPrimary,
                checkedTrackColor = JbrPrimaryBlue
            )
        )
    }
}
