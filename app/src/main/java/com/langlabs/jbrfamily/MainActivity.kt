package com.langlabs.jbrfamily

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.langlabs.jbrfamily.ui.screens.MainShellScreen
import com.langlabs.jbrfamily.ui.theme.JbrFamilyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JbrFamilyTheme {
                MainShellScreen()
            }
        }
    }
}
