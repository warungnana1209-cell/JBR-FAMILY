package com.langlabs.jbrfamily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.langlabs.jbrfamily.core.model.ChatMessage
import com.langlabs.jbrfamily.ui.theme.JbrBubbleOther
import com.langlabs.jbrfamily.ui.theme.JbrBubbleSelf
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary

@Composable
fun ChatBubblePreview(
    message: ChatMessage,
    isMine: Boolean,
    timeLabel: String,
    statusLabel: String,
    onSenderClick: (String) -> Unit,
    onBubbleClick: () -> Unit
) {
    val alignment = if (isMine) Alignment.End else Alignment.Start
    val bubbleColor = if (isMine) JbrBubbleSelf else JbrBubbleOther
    val shape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (isMine) 18.dp else 4.dp,
        bottomEnd = if (isMine) 4.dp else 18.dp
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = alignment
    ) {
        if (!isMine) {
            Text(
                text = message.senderName,
                color = JbrPrimaryBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(start = 6.dp, bottom = 2.dp)
                    .clickable { onSenderClick(message.senderId) }
            )
        }

        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(bubbleColor)
                .clickable { onBubbleClick() }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = highlightRichTokens(message.text),
                color = JbrTextPrimary,
                fontSize = 15.sp,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = timeLabel, color = JbrTextSecondary, fontSize = 11.sp)
                if (isMine) {
                    Text(text = statusLabel, color = JbrTextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

private fun highlightRichTokens(raw: String) = buildAnnotatedString {
    val tokens = raw.split(" ")
    tokens.forEachIndexed { index, token ->
        val isSpecial = token.startsWith("@") ||
            token.startsWith("#") ||
            token.startsWith("http://") ||
            token.startsWith("https://")
        if (isSpecial) {
            withStyle(SpanStyle(color = JbrPrimaryBlue, fontWeight = FontWeight.Medium)) {
                append(token)
            }
        } else {
            append(token)
        }
        if (index < tokens.lastIndex) append(" ")
    }
}
