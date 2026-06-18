package com.example.dacs3.data.model

// Khớp với bảng `books` trong SQL sau khi được Backend chuyển đổi dạng JSON
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val publisher: String?,
    val description: String?,
    val cover_url: String?,
    val price: Double,
    val original_price: Double?,
    val book_type: String,
    val stock: Int,
    val avg_rating: Double,
    val is_active: Boolean, // 🔥 Đổi từ Int thành Boolean ở đây
    val category_id: Int?
)

// Khớp với bảng `courses` trong SQL
data class Course(
    val id: Int,
    val title: String,
    val description: String?,
    val level: String,
    val thumbnail_url: String?,
    val total_lessons: Int,
    val is_published: Boolean, // 🔥 Đổi từ Int thành Boolean luôn cho đồng bộ
    val created_by: Int?
)

data class BookResponse(
    val success: Boolean,
    val data: List<Book>
)

data class CourseResponse(
    val success: Boolean,
    val data: List<Course>
)