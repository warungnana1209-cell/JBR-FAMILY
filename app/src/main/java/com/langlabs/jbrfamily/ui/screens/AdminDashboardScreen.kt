package com.langlabs.jbrfamily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.langlabs.jbrfamily.data.repository.AdminLogItem
import com.langlabs.jbrfamily.data.repository.AdminMemberItem
import com.langlabs.jbrfamily.data.repository.AdminStats
import com.langlabs.jbrfamily.ui.theme.JbrBackground
import com.langlabs.jbrfamily.ui.theme.JbrBorder
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrErrorRed
import com.langlabs.jbrfamily.ui.theme.JbrOnlineGreen
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary

private enum class AdminTab(val label: String) {
    STATS("Statistik"),
    MEMBERS("Members"),
    MODERATION("Moderasi"),
    LOGS("Logs")
}

@Composable
fun AdminDashboardScreen(
    stats: AdminStats,
    members: List<AdminMemberItem>,
    logs: List<AdminLogItem>,
    statusMessage: String?,
    onBack: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onToggleMuteMember: (String, Boolean) -> Unit,
    onToggleBanMember: (String, Boolean) -> Unit,
    onPublishAnnouncement: (String) -> Unit,
    onDeleteMessageById: (String) -> Unit
) {
    var tab by remember { mutableStateOf(AdminTab.STATS) }
    var announcementDraft by remember { mutableStateOf("") }
    var messageIdDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JbrBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = JbrTextPrimary)
                }
                Text("Admin Dashboard", color = JbrTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onLogoutAdmin) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout Admin", tint = JbrErrorRed)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminTab.entries.forEach { item ->
                FilterChip(
                    selected = tab == item,
                    onClick = { tab = item },
                    label = { Text(item.label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = JbrPrimaryBlue,
                        selectedLabelColor = JbrTextPrimary,
                        containerColor = JbrCard,
                        labelColor = JbrTextSecondary
                    )
                )
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Text(text = statusMessage, color = JbrPrimaryBlue, fontSize = 12.sp)
        }

        when (tab) {
            AdminTab.STATS -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Total Member", stats.totalMembers.toString(), Modifier.weight(1f))
                    StatCard("Online", stats.onlineMembers.toString(), Modifier.weight(1f))
                    StatCard("Pesan (Sampel)", stats.totalMessagesSampled.toString(), Modifier.weight(1f))
                }
            }

            AdminTab.MEMBERS -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(members, key = { it.uid }) { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(JbrCard)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.username, color = JbrTextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (member.banned) "Banned" else if (member.online) "Online" else "Offline",
                                    color = if (member.banned) JbrErrorRed else if (member.online) JbrOnlineGreen else JbrTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Row {
                                TextButton(onClick = { onToggleMuteMember(member.uid, !member.muted) }) {
                                    Text(if (member.muted) "Unmute" else "Mute", color = JbrPrimaryBlue)
                                }
                                TextButton(onClick = { onToggleBanMember(member.uid, !member.banned) }) {
                                    Text(if (member.banned) "Unban" else "Ban", color = JbrErrorRed)
                                }
                            }
                        }
                    }
                }
            }

            AdminTab.MODERATION -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(JbrCard)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Pengumuman Grup", color = JbrTextPrimary, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = announcementDraft,
                        onValueChange = { announcementDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Teks pengumuman", color = JbrTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = JbrTextPrimary,
                            unfocusedTextColor = JbrTextPrimary,
                            focusedBorderColor = JbrPrimaryBlue,
                            unfocusedBorderColor = JbrBorder
                        )
                    )
                    Button(
                        onClick = {
                            onPublishAnnouncement(announcementDraft)
                            announcementDraft = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = JbrPrimaryBlue)
                    ) {
                        Text("Kirim Pengumuman", color = JbrTextPrimary)
                    }

                    Text("Hapus Pesan berdasarkan ID", color = JbrTextPrimary, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = messageIdDraft,
                        onValueChange = { messageIdDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("messageId", color = JbrTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = JbrTextPrimary,
                            unfocusedTextColor = JbrTextPrimary,
                            focusedBorderColor = JbrPrimaryBlue,
                            unfocusedBorderColor = JbrBorder
                        )
                    )
                    Button(
                        onClick = {
                            if (messageIdDraft.isNotBlank()) {
                                onDeleteMessageById(messageIdDraft.trim())
                                messageIdDraft = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = JbrErrorRed)
                    ) {
                        Text("Hapus Pesan", color = JbrTextPrimary)
                    }
                }
            }

            AdminTab.LOGS -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(logs, key = { it.logId }) { log ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(JbrCard)
                                .padding(12.dp)
                        ) {
                            Text("${log.action} -> ${log.targetId}", color = JbrTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Admin UID: ${log.adminId}", color = JbrTextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(JbrCard)
            .padding(12.dp)
    ) {
        Text(title, color = JbrTextSecondary, fontSize = 11.sp)
        Text(value, color = JbrTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
