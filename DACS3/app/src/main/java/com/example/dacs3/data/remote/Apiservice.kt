package com.example.dacs3.data.remote

import com.example.dacs3.data.model.AuthResponse
import com.example.dacs3.data.model.LoginRequest
import com.example.dacs3.data.model.RegisterRequest
import com.example.dacs3.data.model.NotificationResponse  // ← thêm
import com.example.dacs3.ui.quiz.QuizQuestion
import com.example.dacs3.ui.quiz.QuizResponse // 🔥 Thêm dòng này để ApiService hiểu cấu trúc QuizResponse
import com.example.dacs3.data.model.BookResponse
import com.example.dacs3.data.model.CourseResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header                              // ← thêm
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path

data class ProgressRequest(
    val user_id: Int,
    val quiz_id: Int
)

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("quizzes/lesson-quiz")
    suspend fun getQuestionsByLesson(@Query("lessonId") lessonId: Int): Response<List<QuizQuestion>> // 🔥 Đổi về List thuần túy> // 🔥 Đã đổi sang QuizResponse

    @POST("quizzes/progress")
    suspend fun updateProgress(@Body request: ProgressRequest): Response<Unit>

    @GET("progress/user/{userId}")  // ← bỏ /api/ ở đầu
    suspend fun getUserProgress(@Path("userId") userId: Int): Response<List<Int>>

    @GET("notifications")
    suspend fun getNotifications(
        @Header("Authorization") token: String
    ): NotificationResponse  // ← không cần Response<> vì đã tự handle
    @GET("books")
    suspend fun getBooks(): BookResponse

    @GET("courses") // ← Thêm endpoint này để lấy khóa học từ SQL
    suspend fun getCourses(): CourseResponse
}