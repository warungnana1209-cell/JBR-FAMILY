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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
fun AdminLoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    lockRemainingSec: Long,
    onBack: () -> Unit,
    onSubmitLogin: (email: String, password: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JbrBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = JbrTextPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(JbrCard)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = JbrPrimaryBlue
                )
                Text(
                    text = "Akses Admin Terverifikasi",
                    color = JbrTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Otorisasi divalidasi lewat Firebase Custom Claims di server.",
                    color = JbrTextSecondary,
                    fontSize = 12.sp
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Email Admin", color = JbrTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JbrTextPrimary,
                    unfocusedTextColor = JbrTextPrimary,
                    focusedBorderColor = JbrPrimaryBlue,
                    unfocusedBorderColor = JbrBorder,
                    cursorColor = JbrPrimaryBlue
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("Password Admin", color = JbrTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JbrTextPrimary,
                    unfocusedTextColor = JbrTextPrimary,
                    focusedBorderColor = JbrPrimaryBlue,
                    unfocusedBorderColor = JbrBorder,
                    cursorColor = JbrPrimaryBlue
                )
            )

            if (lockRemainingSec > 0L) {
                Text(
                    text = "Cooldown aktif: $lockRemainingSec detik",
                    color = JbrErrorRed,
                    fontSize = 12.sp
                )
            } else if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = JbrErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onSubmitLogin(email, password) },
                enabled = !isLoading && lockRemainingSec == 0L,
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
                    Text("Verifikasi Admin", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
