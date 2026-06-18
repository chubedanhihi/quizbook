package com.example.dacs3.data.repository

import com.example.dacs3.data.model.Book
import com.example.dacs3.data.remote.ApiService
import retrofit2.Response

class HomeRepository(private val apiService: ApiService) {

    // Luồng lấy danh sách khóa học ổn định từ trước
    suspend fun getCourses(): Result<List<com.example.dacs3.data.model.Course>> {
        return try {
            val response = apiService.getCourses()
            if (response.isSuccessful && response.body() != null) {
                val courseList = response.body()?.data ?: emptyList()
                Result.success(courseList)
            } else {
                Result.failure(Exception("Lỗi lấy danh sách khóa học"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 🔥 ĐÃ FIX CHÍ MẠNG: Đồng bộ hóa cơ chế bóc tách Response<BookResponse> khớp khít với ApiService
    suspend fun getBooks(): Result<List<Book>> {
        return try {
            val response = apiService.getBooks()

            if (response.isSuccessful && response.body() != null) {
                val bookResponseBody = response.body()!!
                if (bookResponseBody.success) {
                    Result.success(bookResponseBody.data)
                } else {
                    Result.failure(Exception("Không thể lấy danh sách sách từ hệ thống"))
                }
            } else {
                Result.failure(Exception("Lỗi kết nối máy chủ dữ liệu: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}