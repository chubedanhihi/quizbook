package com.example.dacs3.data.model

data class Notification(
    val id: Int,
    val title: String,
    val body: String,
    val type: String,
    val is_read: Boolean,
    val created_at: String
)

data class NotificationResponse(
    val success: Boolean,
    val data: List<Notification>
)