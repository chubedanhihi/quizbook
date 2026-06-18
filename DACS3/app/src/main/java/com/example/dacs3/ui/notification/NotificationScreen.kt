package com.example.dacs3.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dacs3.data.model.Notification
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.utils.SessionManager

@Composable
fun NotificationScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val token = sessionManager.getToken() ?: ""

    val viewModel: NotificationViewModel = viewModel()
    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMsg by viewModel.errorMsg.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadNotifications(token)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // ─── Header ───────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryColor)
                .padding(top = 52.dp, bottom = 16.dp, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Thông báo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                val unreadCount = notifications.count { !it.is_read }
                if (unreadCount > 0) {
                    Text(
                        text = "$unreadCount chưa đọc",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // ─── Nội dung ─────────────────────────────────────
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryColor)
                }
            }

            errorMsg != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = errorMsg ?: "",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.loadNotifications(token) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                        ) {
                            Text("Thử lại", color = Color.White)
                        }
                    }
                }
            }

            notifications.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔔", fontSize = 52.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Chưa có thông báo",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Các thông báo sẽ xuất hiện ở đây",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            else -> {
                val unread = notifications.filter { !it.is_read }
                val read   = notifications.filter { it.is_read }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    if (unread.isNotEmpty()) {
                        item {
                            SectionLabel("Chưa đọc (${unread.size})")
                        }
                        items(unread) { notif ->
                            NotificationItem(notif)
                        }
                    }
                    if (read.isNotEmpty()) {
                        item {
                            SectionLabel("Đã đọc")
                        }
                        items(read) { notif ->
                            NotificationItem(notif)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun NotificationItem(notif: Notification) {
    val (emoji, color, bgColor) = when (notif.type) {
        "reminder" -> Triple("⏰", Color(0xFF7C3AED), Color(0xFFEDE9FE))
        "order"    -> Triple("🛍️", Color(0xFF059669), Color(0xFFD1FAE5))
        else       -> Triple("📢", Color(0xFF2563EB), Color(0xFFDBEAFE))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (!notif.is_read) PrimaryColor.copy(alpha = 0.04f)
                else Color.Transparent
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 20.sp)
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notif.title,
                    fontSize = 14.sp,
                    fontWeight = if (!notif.is_read) FontWeight.Bold else FontWeight.Medium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                // Chấm đỏ chưa đọc
                if (!notif.is_read) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(PrimaryColor, CircleShape)
                    )
                }
            }
            Text(
                text = notif.body,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 3.dp),
                maxLines = 2
            )
            Text(
                text = notif.created_at,
                fontSize = 11.sp,
                color = color,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }

    Divider(
        modifier = Modifier.padding(start = 72.dp),
        color = Color(0xFFF1F5F9),
        thickness = 0.5.dp
    )
}