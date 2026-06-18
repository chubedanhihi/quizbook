package com.example.dacs3.data.repository

import com.example.dacs3.data.model.Book
import com.example.dacs3.data.model.Course
import com.example.dacs3.data.remote.ApiService

class HomeRepository(private val apiService: ApiService) {

    suspend fun getCourses(): Result<List<Course>> {
        return try {
            val response = apiService.getCourses()
            if (response.success) Result.success(response.data)
            else Result.failure(Exception("Lỗi lấy danh sách khóa học"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBooks(): Result<List<Book>> {
        return try {
            val response = apiService.getBooks()
            if (response.success) Result.success(response.data)
            else Result.failure(Exception("Lỗi lấy danh sách sách"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}