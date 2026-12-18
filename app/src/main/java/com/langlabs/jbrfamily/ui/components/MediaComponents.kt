package com.langlabs.jbrfamily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrSurfaceElevated
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary

@Composable
fun VoiceNoteBubble(
    durationMs: Long,
    progress: Float,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit
) {
    val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
    val label = "%02d:%02d".format(totalSec / 60, totalSec % 60)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JbrSurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
            tint = JbrPrimaryBlue,
            modifier = Modifier
                .size(28.dp)
                .clickable { onTogglePlay() }
        )
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(4.dp),
            color = JbrPrimaryBlue,
            trackColor = JbrTextSecondary.copy(alpha = 0.25f)
        )
        Text(
            text = label,
            color = JbrTextSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
fun PhotoBubbleContent(
    imageUrl: String,
    onClick: () -> Unit
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = "Foto grup",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    )
}

@Composable
fun ViewOnceBubbleContent(
    alreadyViewed: Boolean,
    onOpenViewOnce: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JbrSurfaceElevated)
            .clickable(enabled = !alreadyViewed) { onOpenViewOnce() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.LockClock,
            contentDescription = "Foto sekali lihat",
            tint = if (alreadyViewed) JbrTextSecondary else JbrPrimaryBlue
        )
        Text(
            text = if (alreadyViewed) "Foto sekali lihat • Sudah dibuka" else "Foto sekali lihat • Ketuk untuk buka",
            color = if (alreadyViewed) JbrTextSecondary else JbrTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
