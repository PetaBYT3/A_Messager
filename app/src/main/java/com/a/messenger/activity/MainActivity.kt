package com.a.messenger.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.a.messenger.navigation.NavigationDisplay
import com.a.messenger.ui.theme.AMessagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AMessagerTheme {
                NavigationDisplay()
            }
        }
    }
}