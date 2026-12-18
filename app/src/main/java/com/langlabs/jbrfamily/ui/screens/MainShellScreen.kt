package com.langlabs.jbrfamily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.langlabs.jbrfamily.core.model.ChatMessage
import com.langlabs.jbrfamily.core.model.DeliveryStatus
import com.langlabs.jbrfamily.ui.components.ChatBubblePreview
import com.langlabs.jbrfamily.ui.components.JbrBottomBar
import com.langlabs.jbrfamily.ui.navigation.Routes
import com.langlabs.jbrfamily.ui.theme.JbrBackground
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary

@Composable
fun MainShellScreen(
    onOpenAdminGesture: () -> Unit = {}
) {
    var currentRoute by remember { mutableStateOf(Routes.CHAT) }
    var headerTaps by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = JbrBackground,
        bottomBar = {
            JbrBottomBar(
                currentRoute = currentRoute,
                unreadCount = 0,
                onSelectRoute = { currentRoute = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(JbrBackground),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(JbrCard)
                    .padding(14.dp)
            ) {
                Text(
                    text = "JBR Family",
                    color = JbrTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "LangLabs • Dark Navy UI Ready",
                    color = JbrTextSecondary,
                    fontSize = 12.sp
                )
            }

            when (currentRoute) {
                Routes.CHAT -> {
                    ChatBubblePreview(
                        message = ChatMessage(
                            messageId = "preview_1",
                            senderId = "u_admin",
                            senderName = "Admin JBR",
                            text = "Selamat datang di #JBRFamily cek https://langlabs.id"
                        ),
                        isMine = false,
                        timeLabel = "01:30",
                        statusLabel = "",
                        onSenderClick = {},
                        onBubbleClick = {}
                    )
                    ChatBubblePreview(
                        message = ChatMessage(
                            messageId = "preview_2",
                            senderId = "me",
                            senderName = "Saya",
                            text = "Siap @AdminJBR, UI Tahap 3 sudah tampil.",
                            deliveryStatus = DeliveryStatus.SENT
                        ),
                        isMine = true,
                        timeLabel = "01:31",
                        statusLabel = "Terkirim",
                        onSenderClick = {},
                        onBubbleClick = {
                            headerTaps += 1
                            if (headerTaps >= 5) {
                                headerTaps = 0
                                onOpenAdminGesture()
                            }
                        }
                    )
                }
                Routes.MEMBERS -> {
                    Text(
                        text = "Daftar member aktif akan terhubung ke Firestore di Tahap 6.",
                        color = JbrTextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                Routes.SETTINGS -> {
                    Text(
                        text = "Pengaturan profil, notifikasi, media, dan privasi di Tahap 11.",
                        color = JbrTextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
