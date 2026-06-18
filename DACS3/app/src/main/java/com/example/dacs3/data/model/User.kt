package com.example.dacs3.data.model

import com.google.gson.annotations.SerializedName

// 1. Thông tin người dùng trả về từ server
data class User(
    val id: Int,
    val fullName: String,
    val email: String,
    val avatarUrl: String?,
    val role: String
)

// 2. Class gửi đi để Đăng nhập
data class LoginRequest(
    val email: String,
    val password: String
)

// 3. Class gửi đi để Đăng ký (ĐÃ SỬA LỖI 500 Ở ĐÂY)
data class RegisterRequest(
    @SerializedName("fullName") // Cực kỳ quan trọng để khớp với MySQL của bạn
    val fullName: String,
    val email: String,
    val password: String
)

// 4. Cấu trúc phản hồi chung từ API
data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: AuthData?
)

data class AuthData(
    val token: String,
    val user: User
)