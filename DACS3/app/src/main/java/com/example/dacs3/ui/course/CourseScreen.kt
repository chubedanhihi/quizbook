package com.example.dacs3.ui.course

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.remote.RetrofitClient
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.google.gson.annotations.SerializedName

// MODEL ĐỘNG CHUẨN UI
data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val level: String,
    @SerializedName("thumbnail_url") val thumbnail_url: String?,
    @SerializedName("total_lessons") val total_lessons: Int,
    @SerializedName("completed_lessons") val completed_lessons: Int = 0,
    // 🔥 ĐÃ FIX: Thêm SerializedName này để Gson nhận diện mảng lessons lồng nhau đổ từ SQL sang màn hình Chi tiết
    @SerializedName("lessons") val lessons: List<Lesson>? = emptyList()
)

val levelFilters = listOf("Tất cả", "A1", "A2", "B1", "B2", "C1")

@Composable
fun CourseScreen(onCourseClick: (Course) -> Unit = {}) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("Tất cả") }

    var dynamicCourseList by remember { mutableStateOf<List<Course>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val apiService = remember { RetrofitClient.instance }

    // KẾT NỐI API VÀ ÁNH XẠ DỮ LIỆU AN TOÀN CHỐNG SẬP APP
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            val response = apiService.getCourses()
            if (response.isSuccessful && response.body() != null) {
                val rawData = response.body()?.data
                if (rawData != null) {
                    // 🔥 ĐÃ FIX DỨT ĐIỂM: Ánh xạ chuyển đổi an toàn từ Model gốc sang chuẩn dữ liệu Course UI
                    dynamicCourseList = rawData.map { modelCourse ->
                        Course(
                            id = modelCourse.id,
                            title = modelCourse.title,
                            description = modelCourse.description ?: "",
                            level = modelCourse.level,
                            thumbnail_url = modelCourse.thumbnail_url,
                            total_lessons = modelCourse.total_lessons,
                            completed_lessons = 0,
                            // 🔥 ĐÃ FIX: Giữ nguyên mảng bài học ban đầu từ API trả về (nếu có) thay vì ép cứng emptyList()
                            lessons = modelCourse.lessons
                        )
                    }
                }
                Log.d("API_COURSES", "Nạp thành công ${dynamicCourseList.size} khóa học từ SQL.")
            }
        } catch (e: Exception) {
            Log.e("API_COURSES_ERROR", "Lỗi nạp danh sách khóa học: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    val filteredCourses = dynamicCourseList.filter { course ->
        val matchSearch = searchQuery.isEmpty() ||
                course.title.contains(searchQuery, ignoreCase = true)
        val matchLevel = selectedLevel == "Tất cả" || course.level == selectedLevel
        matchSearch && matchLevel
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // ─── Header ───────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryColor)
                .padding(top = 52.dp, start = 24.dp, end = 24.dp, bottom = 20.dp)
        ) {
            Column {
                Text(text = "Khoá học", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "${dynamicCourseList.size} khoá học có sẵn", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), modifier = Modifier.padding(top = 2.dp))
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // ─── Search bar ───────────────────────────────
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        placeholder = { Text("Tìm khoá học...", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryColor,
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White
                        )
                    )
                }

                // ─── Level filter tabs ─────────────────────────
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(levelFilters) { level ->
                            val isSelected = selectedLevel == level
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) PrimaryColor else Color.White,
                                modifier = Modifier.clickable { selectedLevel = level }
                            ) {
                                Text(
                                    text = level,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // ─── Course list ──────────────────────────────
                if (filteredCourses.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🔍", fontSize = 40.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Không tìm thấy khoá học tương ứng", color = TextSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                } else {
                    items(filteredCourses) { course ->
                        CourseCard(course = course, onClick = { onCourseClick(course) })
                    }
                }
            }
        }
    }
}

@Composable
fun CourseCard(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = course.thumbnail_url ?: "💬", fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = course.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                    Surface(shape = RoundedCornerShape(6.dp), color = PrimaryColor.copy(alpha = 0.1f)) {
                        Text(text = course.level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = course.description, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
                Spacer(modifier = Modifier.height(8.dp))

                val progress = if (course.total_lessons > 0) course.completed_lessons.toFloat() / course.total_lessons else 0f

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = PrimaryColor,
                    trackColor = Color(0xFFEDE9FE)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${course.completed_lessons}/${course.total_lessons} bài học", fontSize = 11.sp, color = TextSecondary)
            }
        }
    }
}