package com.example.dacs3.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.utils.SessionManager

@Composable
fun EditProfileScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    // Load thông tin hiện tại từ SessionManager
    var fullName by remember { mutableStateOf(sessionManager.getUserName() ?: "") }
    var email    by remember { mutableStateOf(sessionManager.getUserEmail() ?: "") }
    var phone    by remember { mutableStateOf("") }

    // Đổi mật khẩu
    var currentPassword    by remember { mutableStateOf("") }
    var newPassword        by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var showCurrentPass    by remember { mutableStateOf(false) }
    var showNewPass        by remember { mutableStateOf(false) }
    var showConfirmPass    by remember { mutableStateOf(false) }

    var isSaving       by remember { mutableStateOf(false) }
    var showSuccess    by remember { mutableStateOf(false) }
    var errorMessage   by remember { mutableStateOf<String?>(null) }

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
                .padding(top = 52.dp, bottom = 16.dp, start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }
            Text(
                text = "Chỉnh sửa hồ sơ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = {
                    // Validate
                    if (fullName.isBlank()) {
                        errorMessage = "Vui lòng nhập họ và tên"
                        return@TextButton
                    }
                    // Lưu vào SessionManager
                    isSaving = true
                    sessionManager.saveSession(
                        token  = sessionManager.getToken() ?: "",
                        userId = sessionManager.getUserId(),
                        name   = fullName,
                        email  = email,
                        role   = sessionManager.getUserRole() ?: "student",
                        avatar = null
                    )
                    isSaving = false
                    showSuccess = true
                }
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Lưu",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ─── Avatar ───────────────────────────────────
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(PrimaryColor)
                                .border(3.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        // Nút chỉnh sửa avatar
                        Surface(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.BottomEnd),
                            shape = CircleShape,
                            color = PrimaryColor
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Đổi ảnh đại diện",
                        fontSize = 13.sp,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ─── Thông tin cơ bản ─────────────────────────
            ProfileSection(title = "Thông tin cơ bản") {
                ProfileTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Họ và tên",
                    icon = Icons.Default.Person
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = false // Email không cho đổi
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProfileTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Số điện thoại",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    placeholder = "Chưa cập nhật"
                )
            }

            // ─── Đổi mật khẩu ─────────────────────────────
            ProfileSection(title = "Đổi mật khẩu") {
                PasswordTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = "Mật khẩu hiện tại",
                    visible = showCurrentPass,
                    onToggle = { showCurrentPass = !showCurrentPass }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PasswordTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = "Mật khẩu mới",
                    visible = showNewPass,
                    onToggle = { showNewPass = !showNewPass }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PasswordTextField(
                    value = confirmNewPassword,
                    onValueChange = { confirmNewPassword = it },
                    label = "Xác nhận mật khẩu mới",
                    visible = showConfirmPass,
                    onToggle = { showConfirmPass = !showConfirmPass }
                )

                if (newPassword.isNotEmpty() && confirmNewPassword.isNotEmpty()
                    && newPassword != confirmNewPassword
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mật khẩu xác nhận không khớp",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (newPassword.isNotEmpty() && newPassword.length < 6) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mật khẩu mới phải có ít nhất 6 ký tự",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // ─── Hiện lỗi ─────────────────────────────────
            errorMessage?.let {
                Text(
                    text = it,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ─── Nút lưu ──────────────────────────────────
            Button(
                onClick = {
                    if (fullName.isBlank()) {
                        errorMessage = "Vui lòng nhập họ và tên"
                        return@Button
                    }
                    if (newPassword.isNotEmpty() && newPassword != confirmNewPassword) {
                        errorMessage = "Mật khẩu xác nhận không khớp"
                        return@Button
                    }
                    errorMessage = null
                    isSaving = true
                    sessionManager.saveSession(
                        token  = sessionManager.getToken() ?: "",
                        userId = sessionManager.getUserId(),
                        name   = fullName,
                        email  = email,
                        role   = sessionManager.getUserRole() ?: "student",
                        avatar = null
                    )
                    isSaving = false
                    showSuccess = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Save, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lưu thay đổi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // ─── Dialog thành công ────────────────────────────────
    if (showSuccess) {
        AlertDialog(
            onDismissRequest = {
                showSuccess = false
                onBack()
            },
            icon = { Text(text = "✅", fontSize = 32.sp) },
            title = {
                Text(
                    text = "Cập nhật thành công!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = "Thông tin hồ sơ của bạn đã được lưu.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccess = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                ) {
                    Text(text = "OK", color = Color.White)
                }
            }
        )
    }
}

// ─── Reusable Composables ─────────────────────────────────

@Composable
private fun ProfileSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder, color = TextSecondary) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        leadingIcon = { Icon(icon, contentDescription = null, tint = TextSecondary) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        enabled = enabled,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryColor,
            unfocusedBorderColor = Color(0xFFE5E7EB),
            disabledBorderColor = Color(0xFFE5E7EB),
            disabledTextColor = TextSecondary,
            disabledLabelColor = TextSecondary
        )
    )
}

@Composable
private fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggle: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        leadingIcon = {
            Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary)
        },
        trailingIcon = {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryColor,
            unfocusedBorderColor = Color(0xFFE5E7EB)
        )
    )
}