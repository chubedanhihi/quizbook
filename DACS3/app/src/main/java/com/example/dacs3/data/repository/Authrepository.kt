package com.example.dacs3.data.repository

import com.example.dacs3.data.model.AuthResponse
import com.example.dacs3.data.model.LoginRequest
import com.example.dacs3.data.model.RegisterRequest // Thêm dòng này để hết lỗi dòng 30
import com.example.dacs3.data.remote.RetrofitClient

class AuthRepository {

    private val api = RetrofitClient.instance
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Đăng nhập thất bại"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Không thể kết nối server"))
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Result<AuthResponse> {
        return try {
            // Bây giờ dòng này sẽ không còn bị báo đỏ nữa
            val response = api.register(RegisterRequest(fullName, email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Đăng ký thất bại"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Không thể kết nối server"))
        }
    }
}