package com.example.dacs3.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.utils.SessionManager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToOrders: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    onNavigateToMyBooks: () -> Unit = {}  // ← thêm
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    // Dùng state để cập nhật khi quay lại từ EditProfile
    var userName  by remember { mutableStateOf(sessionManager.getUserName()  ?: "Học viên") }
    var userEmail by remember { mutableStateOf(sessionManager.getUserEmail() ?: "") }

    // Reload khi màn hình được focus lại
    LaunchedEffect(Unit) {
        userName  = sessionManager.getUserName()  ?: "Học viên"
        userEmail = sessionManager.getUserEmail() ?: ""
    }

    var showLogoutDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(scrollState) // <--- THÊM DÒNG NÀY ĐỂ CUỘN ĐƯỢC
    ) {
        // ─── Header ───────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryColor)
                .padding(top = 52.dp, bottom = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = userName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = userEmail,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Nút chỉnh sửa nhanh
                OutlinedButton(
                    onClick = onNavigateToEditProfile,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Chỉnh sửa hồ sơ",
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ─── Menu items ───────────────────────────────────
        ProfileMenuItem(emoji = "👤", title = "Chỉnh sửa hồ sơ",
            subtitle = "Tên, email, số điện thoại",
            onClick = onNavigateToEditProfile)

        ProfileMenuItem(emoji = "🛍️", title = "Đơn hàng của tôi",
            subtitle = "Xem lịch sử mua hàng",
            onClick = onNavigateToOrders)
        ProfileMenuItem(emoji = "📖", title = "Sách đã mua",
            subtitle = "Thư viện sách điện tử",
            onClick = onNavigateToMyBooks)  // ← thêm tham số này

        ProfileMenuItem(emoji = "🔔", title = "Thông báo",
            subtitle = "Cài đặt nhắc nhở học tập",
            onClick = onNavigateToNotifications)

        ProfileMenuItem(emoji = "🔒", title = "Bảo mật",
            subtitle = "Đổi mật khẩu",
            onClick = onNavigateToEditProfile)

        ProfileMenuItem(emoji = "❓", title = "Trợ giúp",
            subtitle = "FAQ và liên hệ hỗ trợ",
            onClick = onNavigateToHelp)


        Spacer(modifier = Modifier.height(16.dp))

        // ─── Nút đăng xuất ────────────────────────────────
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFE4E6)
            )
        ) {
            Text(
                text = "Đăng xuất",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE11D48)
            )
        }

        // Phiên bản app
        Text(
            text = "EnglishApp v1.0.0",
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }

    // ─── Dialog xác nhận đăng xuất ───────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = { Text(text = "👋", fontSize = 28.sp) },
            title = {
                Text(text = "Đăng xuất?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = "Bạn có chắc muốn đăng xuất khỏi tài khoản không?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        sessionManager.clearSession()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text(text = "Đăng xuất", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutDialog = false }) {
                    Text(text = "Huỷ")
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    emoji: String,
    title: String,
    subtitle: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
        }

        Text(text = "›", fontSize = 22.sp, color = TextSecondary)
    }

    Divider(
        modifier = Modifier.padding(start = 74.dp, end = 20.dp),
        color = Color(0xFFF1F5F9),
        thickness = 1.dp
    )
}