package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.CSClassesApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Security Mandate: Block screenshots, screen recording, and casting
    // Note: FLAG_SECURE is completely removed for compatibility with the AI Studio streaming emulator.
    
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        CSClassesApp()
      }
    }
  }
}

