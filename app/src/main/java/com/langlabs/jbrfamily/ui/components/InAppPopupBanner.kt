package com.langlabs.jbrfamily.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary
import kotlinx.coroutines.delay

data class PopupNotificationItem(
    val id: String,
    val senderName: String,
    val preview: String,
    val groupId: String = "jbr_main"
)

@Composable
fun InAppPopupOverlay(
    popup: PopupNotificationItem?,
    durationSec: Int,
    position: String,
    showPreview: Boolean,
    onOpenChat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    LaunchedEffect(popup?.id, durationSec) {
        if (popup != null) {
            delay((durationSec.coerceIn(2, 12)) * 1000L)
            onDismiss()
        }
    }

    val isTop = position != "bottom"
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 20.dp),
        contentAlignment = if (isTop) Alignment.TopCenter else Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = popup != null,
            enter = slideInVertically(initialOffsetY = { if (isTop) -it else it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { if (isTop) -it else it }) + fadeOut()
        ) {
            popup?.let { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(JbrCard)
                        .border(1.dp, JbrPrimaryBlue.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                        .clickable { onOpenChat(item.groupId) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.senderName} • JBR Family",
                            color = JbrPrimaryBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (showPreview) item.preview else "Pesan grup baru masuk",
                            color = JbrTextPrimary,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup popup",
                            tint = JbrTextSecondary
                        )
                    }
                }
            }
        }
    }
}
