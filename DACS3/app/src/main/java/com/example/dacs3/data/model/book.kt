package com.example.dacs3.data.model

import com.google.gson.annotations.SerializedName
import com.example.dacs3.ui.course.Lesson // 🔥 Import Class Lesson của UI để đồng bộ dữ liệu bài học

// ─── 1. CẤU TRÚC DỮ LIỆU BOOK (SÁCH) ──────────────────────────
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
    val is_active: Boolean,
    val category_id: Int?,
    // 🔥 ĐÃ THÊM: Khai báo trường này để khớp 100% với BookDetailScreen và API phẳng từ Node.js
    val category_name: String? = null
)

data class BookResponse(
    val success: Boolean,
    val data: List<Book>
)

// ─── 2. CẤU TRÚC DỮ LIỆU COURSE (KHÓA HỌC ĐÃ ĐỒNG BỘ) ──────────
data class CourseResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<Course>
)

data class Course(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("level") val level: String,
    @SerializedName("thumbnail_url") val thumbnail_url: String?,
    @SerializedName("total_lessons") val total_lessons: Int,
    @SerializedName("completed_lessons") val completed_lessons: Int = 0,

    // Mảng bài học lồng nhau giúp CourseScreen bốc .lessons không lỗi
    @SerializedName("lessons") val lessons: List<Lesson>? = emptyList()
)