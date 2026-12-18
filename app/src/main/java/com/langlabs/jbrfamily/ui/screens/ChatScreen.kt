package com.langlabs.jbrfamily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.langlabs.jbrfamily.core.model.ChatMessage
import com.langlabs.jbrfamily.core.model.DeliveryStatus
import com.langlabs.jbrfamily.core.model.UserProfile
import com.langlabs.jbrfamily.core.util.MentionParser
import com.langlabs.jbrfamily.ui.components.ChatBubblePreview
import com.langlabs.jbrfamily.ui.theme.JbrBackground
import com.langlabs.jbrfamily.ui.theme.JbrBorder
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrErrorRed
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    selfUid: String,
    messages: List<ChatMessage>,
    members: List<UserProfile>,
    typingUsers: List<String>,
    isLoading: Boolean,
    isLoadingOlder: Boolean,
    errorMessage: String?,
    replyTarget: ChatMessage?,
    onSetReplyTarget: (ChatMessage?) -> Unit,
    onLoadOlder: () -> Unit,
    onSendText: (text: String, replyTo: String?, mentions: List<String>) -> Unit,
    onRetryMessage: (ChatMessage) -> Unit,
    onDeleteOwnMessage: (ChatMessage) -> Unit,
    onTypingChanged: (Boolean) -> Unit,
    onOpenMemberProfile: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    var draft by remember { mutableStateOf("") }
    var activeMessageAction by remember { mutableStateOf<ChatMessage?>(null) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val mentionQuery = MentionParser.activeMentionQuery(draft)
    val mentionSuggestions = remember(mentionQuery, members) {
        if (mentionQuery == null) emptyList()
        else members.filter { it.username.lowercase().contains(mentionQuery) }.take(5)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JbrBackground)
    ) {
        if (isLoading && messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = JbrPrimaryBlue)
            }
        } else if (!errorMessage.isNullOrBlank() && messages.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(errorMessage, color = JbrErrorRed, fontSize = 14.sp)
                TextButton(onClick = onLoadOlder) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = JbrPrimaryBlue)
                    Text("Coba Lagi", color = JbrPrimaryBlue, modifier = Modifier.padding(start = 6.dp))
                }
            }
        } else if (messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Belum ada pesan di JBR Family.", color = JbrTextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoadingOlder) {
                            CircularProgressIndicator(color = JbrPrimaryBlue)
                        } else {
                            TextButton(onClick = onLoadOlder) {
                                Text("Muat pesan sebelumnya", color = JbrTextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                items(messages, key = { it.messageId }) { msg ->
                    val isMine = msg.senderId == selfUid
                    val timeLabel = remember(msg.createdAt) {
                        if (msg.createdAt == 0L) ""
                        else SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.createdAt))
                    }
                    val statusLabel = when (msg.deliveryStatus) {
                        DeliveryStatus.SENDING -> "Mengirim..."
                        DeliveryStatus.SENT -> "Terkirim"
                        DeliveryStatus.FAILED -> "Gagal • Tap retry"
                    }
                    ChatBubblePreview(
                        message = msg,
                        isMine = isMine,
                        timeLabel = timeLabel,
                        statusLabel = statusLabel,
                        onSenderClick = onOpenMemberProfile,
                        onBubbleClick = {
                            if (msg.deliveryStatus == DeliveryStatus.FAILED) {
                                onRetryMessage(msg)
                            } else {
                                activeMessageAction = msg
                            }
                        }
                    )
                }
            }
        }

        if (typingUsers.isNotEmpty()) {
            Text(
                text = "${typingUsers.take(2).joinToString(", ")} sedang mengetik...",
                color = JbrTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        activeMessageAction?.let { target ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(JbrCard)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Aksi pesan", color = JbrTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row {
                    TextButton(onClick = {
                        onSetReplyTarget(target)
                        activeMessageAction = null
                    }) { Text("Balas", color = JbrPrimaryBlue) }
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(target.text))
                        activeMessageAction = null
                    }) { Text("Salin", color = JbrTextPrimary) }
                    if (target.senderId == selfUid) {
                        TextButton(onClick = {
                            onDeleteOwnMessage(target)
                            activeMessageAction = null
                        }) { Text("Hapus", color = JbrErrorRed) }
                    }
                    IconButton(onClick = { activeMessageAction = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = JbrTextSecondary)
                    }
                }
            }
        }

        if (mentionSuggestions.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(JbrCard)
            ) {
                mentionSuggestions.forEach { member ->
                    Text(
                        text = "@${member.username}",
                        color = JbrPrimaryBlue,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val prefix = draft.substringBeforeLast('@')
                                draft = "$prefix@${member.username} "
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        replyTarget?.let { reply ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(JbrCard)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Membalas ${reply.senderName}: ${reply.text}",
                    color = JbrTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                IconButton(onClick = { onSetReplyTarget(null) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Batal balas", tint = JbrTextSecondary)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(JbrCard)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = {
                    draft = it
                    onTypingChanged(it.isNotBlank())
                },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tulis pesan atau @member...", color = JbrTextSecondary) },
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JbrTextPrimary,
                    unfocusedTextColor = JbrTextPrimary,
                    focusedBorderColor = JbrPrimaryBlue,
                    unfocusedBorderColor = JbrBorder,
                    cursorColor = JbrPrimaryBlue
                )
            )
            IconButton(
                onClick = {
                    val clean = draft.trim()
                    if (clean.isNotEmpty()) {
                        val mentions = MentionParser.extractValidMentionUids(clean, members)
                        onSendText(clean, replyTarget?.messageId, mentions)
                        draft = ""
                        onSetReplyTarget(null)
                        onTypingChanged(false)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Kirim",
                    tint = JbrPrimaryBlue
                )
            }
        }
    }
}
