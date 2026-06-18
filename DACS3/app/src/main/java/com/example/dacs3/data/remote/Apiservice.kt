package com.example.dacs3.data.remote

import com.example.dacs3.data.model.AuthResponse
import com.example.dacs3.data.model.LoginRequest
import com.example.dacs3.data.model.RegisterRequest
import com.example.dacs3.data.model.NotificationResponse
import com.example.dacs3.ui.quiz.QuizResponse
import com.example.dacs3.ui.lesson.VocabResponse
import com.example.dacs3.data.model.BookResponse
import com.example.dacs3.data.model.CourseResponse
import com.example.dacs3.ui.order.Order
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

// 🔥 CẤU TRÚC ĐỒNG BỘ BACKEND: Biến phẳng chứa bookId thay vì object book lồng nhau để tránh lỗi undefined ở Node.js
data class FlatCartItem(
    @SerializedName("bookId") val bookId: Int,
    @SerializedName("quantity") val quantity: Int
)

// 🔥 CẤU TRÚC ĐỒNG BỘ BACKEND: Khớp khít 100% với req.body bóc tách ở controller Node.js của bạn
data class OrderRequest(
    val shippingAddress: String,
    val paymentMethod: String,
    val note: String,
    val items: List<FlatCartItem>
)

data class ProgressRequest(val user_id: Int, val quiz_id: Int)
data class CourseDetailResponse(val success: Boolean, val data: com.example.dacs3.ui.course.Course)

// Đồng bộ bóc tách gói JSON phản hồi từ hàm res.status(201).json({ success, message, data }) của Node.js
data class OrderResponse(
    val success: Boolean,
    val message: String,
    val data: OrderDataResponse?
)

data class OrderDataResponse(
    val orderCode: String,
    val totalAmount: Double,
    val status: String
)

data class OrderHistoryResponse(
    val success: Boolean,
    val data: List<Order>
)

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("quizzes/questions")
    suspend fun getQuestionsByLesson(@Query("lesson_id") lessonId: Int): Response<QuizResponse>

    @GET("vocabularies/lesson")
    suspend fun getVocabulariesByLesson(@Query("lesson_id") lessonId: Int): Response<VocabResponse>

    @POST("quizzes/progress")
    suspend fun updateProgress(@Body request: ProgressRequest): Response<Unit>

    @GET("progress/user/{userId}")
    suspend fun getUserProgress(@Path("userId") userId: Int): Response<List<Int>>

    @GET("notifications")
    suspend fun getNotifications(@Header("Authorization") token: String): NotificationResponse

    @GET("books")
    suspend fun getBooks(): Response<BookResponse>

    @GET("courses")
    suspend fun getCourses(): Response<CourseResponse>

    @GET("courses/{id}")
    suspend fun getCourseById(@Path("id") id: Int): Response<CourseDetailResponse>

    // Truyền gói cấu trúc OrderRequest đã được phẳng hóa sang Backend Node.js
    @POST("orders")
    suspend fun createOrder(
        @Header("Authorization") token: String,
        @Body orderData: OrderRequest
    ): Response<OrderResponse>

    @GET("orders")
    suspend fun getOrderHistory(@Header("Authorization") token: String): Response<OrderHistoryResponse>
}