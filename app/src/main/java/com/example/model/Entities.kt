package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "users")
data class User(
    @PrimaryKey val userId: String, // 11A001 etc.
    val pin: String,
    val deviceId: String? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "materials")
data class MaterialFile(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val type: String, // "PDF" or "PPT"
    val subject: String,
    val content: String, // We'll just store mockup content text since we can't really upload raw PDF bytes easily without storage. Wait, the prompt says "Admin should upload PDF/PPT". For prototype, we'll simulate this by allowing admin to create a file with a title and some text content that represents the secure document.
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfig(
    @PrimaryKey val configKey: String,
    val value: String
)
