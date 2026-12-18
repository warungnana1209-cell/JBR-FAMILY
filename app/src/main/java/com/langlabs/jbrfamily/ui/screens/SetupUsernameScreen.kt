package com.langlabs.jbrfamily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.langlabs.jbrfamily.ui.theme.JbrBackground
import com.langlabs.jbrfamily.ui.theme.JbrBorder
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrErrorRed
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary

@Composable
fun SetupUsernameScreen(
    memberCodePreview: String,
    isLoading: Boolean,
    errorMessage: String?,
    onSaveUsername: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JbrBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(JbrCard)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Selamat Datang di JBR Family",
                color = JbrTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tanpa formulir login. ID anonim otomatis: $memberCodePreview",
                color = JbrTextSecondary,
                fontSize = 13.sp
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Nama Tampilan", color = JbrTextSecondary) },
                placeholder = { Text("Contoh: Ade", color = JbrTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JbrTextPrimary,
                    unfocusedTextColor = JbrTextPrimary,
                    focusedBorderColor = JbrPrimaryBlue,
                    unfocusedBorderColor = JbrBorder,
                    cursorColor = JbrPrimaryBlue
                )
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = JbrErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onSaveUsername(username) },
                enabled = !isLoading && username.trim().length >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JbrPrimaryBlue,
                    contentColor = JbrTextPrimary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = JbrTextPrimary)
                } else {
                    Text("Masuk ke Grup", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
