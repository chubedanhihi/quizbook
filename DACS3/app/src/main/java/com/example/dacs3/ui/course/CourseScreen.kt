package com.example.dacs3.ui.course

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
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary

// Data class cho khoá học
data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val level: String,
    val totalLessons: Int,
    val completedLessons: Int,
    val emoji: String,
    val color: Color
)

// Data cho các tab lọc
val levelFilters = listOf("Tất cả", "A1", "A2", "B1", "B2", "C1")

// Dữ liệu mẫu — sẽ thay bằng API sau
val courseList = listOf(
    Course(1, "Tiếng Anh A1 - Cơ bản", "Học từ vựng và ngữ pháp cơ bản", "A1", 20, 0, "🔤", Color(0xFFEDE9FE)),
    Course(2, "Tiếng Anh A2 - Sơ cấp", "Giao tiếp hàng ngày đơn giản", "A2", 25, 0, "💬", Color(0xFFD1FAE5)),
    Course(3, "Tiếng Anh B1 - Trung cấp", "Làm việc và học tập bằng tiếng Anh", "B1", 30, 0, "📝", Color(0xFFFEF3C7)),
    Course(4, "Tiếng Anh B2 - Trên trung cấp", "Thành thạo giao tiếp tiếng Anh", "B2", 35, 0, "🎯", Color(0xFFFFE4E6)),
    Course(5, "IELTS Preparation", "Luyện thi IELTS từ 6.0+", "C1", 40, 0, "🏆", Color(0xFFDBEAFE)),
    Course(6, "Business English", "Tiếng Anh thương mại chuyên nghiệp", "B2", 28, 0, "💼", Color(0xFFF0FDF4)),
)

@Composable
fun CourseScreen(onCourseClick: (Course) -> Unit = {}) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("Tất cả") }

    // Lọc khoá học theo search và level
    val filteredCourses = courseList.filter { course ->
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
                Text(
                    text = "Khoá học",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${courseList.size} khoá học có sẵn",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // ─── Search bar ───────────────────────────────
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Tìm khoá học...", color = TextSecondary) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                    },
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🔍", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Không tìm thấy khoá học",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredCourses) { course ->
                    CourseCard(
                        course = course,
                        onClick = { onCourseClick(course) }
                    )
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
            // Emoji icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(course.color),
                contentAlignment = Alignment.Center
            ) {
                Text(text = course.emoji, fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = course.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    // Level badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PrimaryColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = course.level,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = course.description,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Progress bar
                val progress = if (course.totalLessons > 0)
                    course.completedLessons.toFloat() / course.totalLessons else 0f

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryColor,
                    trackColor = Color(0xFFEDE9FE)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${course.completedLessons}/${course.totalLessons} bài học",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}