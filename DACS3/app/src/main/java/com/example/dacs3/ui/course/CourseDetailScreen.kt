package com.example.dacs3.ui.course

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.PrimaryColor
import com.google.gson.annotations.SerializedName // 🔥 Thêm import này

data class Lesson(
    val id: Int,
    @SerializedName("course_id") val course_id: Int,
    val title: String,
    val type: String,
    @SerializedName("duration_minutes") val duration_minutes: Int, // Đồng bộ trường lưu phút học từ SQL
    @SerializedName("order_index") val order_index: Int,
    val isCompleted: Boolean = false,
    val isLocked: Boolean = false
)

@Composable
fun CourseDetailScreen(
    course: Course,
    completedQuizIds: List<Int> = emptyList(), // Danh sách ID tiến độ đã hoàn thành từ MainScreen
    onBack: () -> Unit = {},
    onLessonClick: (Lesson) -> Unit = {},
    onStartQuiz: () -> Unit = {}
) {
    // Trích xuất danh sách bài học động lồng bên trong khóa học bốc từ SQL về
    val currentLessons = course.lessons ?: emptyList()

    // 🔥 ĐÃ FIX CÚ PHÁP CHUẨN KOTLIN: Đọc kích thước mảng size (không có ngoặc tròn)
    val totalLessonsCount = currentLessons.size
    val completedCount = currentLessons.count { lesson -> completedQuizIds.contains(lesson.id) }
    val progress = if (totalLessonsCount > 0) completedCount.toFloat() / totalLessonsCount else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // ─── 1. HEADER KHÓA HỌC ───────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryColor)
                    .padding(top = 52.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
            ) {
                Column {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = course.thumbnail_url ?: "💬", fontSize = 26.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = course.level,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = course.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatItem(
                            modifier = Modifier.weight(1f),
                            icon = "📚",
                            value = "$totalLessonsCount",
                            label = "Bài học"
                        )
                        StatItem(
                            modifier = Modifier.weight(1f),
                            icon = "✅",
                            value = "$completedCount",
                            label = "Đã học"
                        )
                        StatItem(
                            modifier = Modifier.weight(1f),
                            icon = "⏱",
                            value = "${currentLessons.sumOf { it.duration_minutes }}p",
                            label = "Tổng thời gian"
                        )
                    }
                }
            }
        }

        // ─── 2. CARD TIẾN ĐỘ HỌC TẬP ───────────────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tiến độ học tập",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937)
                        )
                        Text(
                            text = "$completedCount/$totalLessonsCount bài",
                            fontSize = 13.sp,
                            color = PrimaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = PrimaryColor,
                        trackColor = Color(0xFFEDE9FE)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${(progress * 100).toInt()}% hoàn thành",
                        fontSize = 12.sp,
                        color = Color(0xFF4B5563)
                    )
                }
            }
        }

        // ─── 3. NÚT ĐIỀU HƯỚNG THÔNG MINH ──────────────────
        item {
            val nextLesson = currentLessons.find { lesson -> !completedQuizIds.contains(lesson.id) } ?: currentLessons.firstOrNull()

            Button(
                onClick = { nextLesson?.let { onLessonClick(it) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (completedCount == 0) "Bắt đầu học" else "Tiếp tục học",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // ─── 4. TIÊU ĐỀ NỘI DUNG KHÓA HỌC ──────────────────
        item {
            Text(
                text = "Nội dung khoá học",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp)
            )
        }

        // ─── 5. DANH SÁCH BÀI HỌC ĐỘNG ─────────────────────
        itemsIndexed(currentLessons) { index, staticLesson ->
            val isLessonCompleted = completedQuizIds.contains(staticLesson.id)

            val dynamicLesson = staticLesson.copy(
                isCompleted = isLessonCompleted,
                isLocked = false
            )

            LessonItem(
                index = index + 1,
                lesson = dynamicLesson,
                onClick = { onLessonClick(dynamicLesson) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatItem(modifier: Modifier, icon: String, value: String, label: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.15f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 16.sp)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun LessonItem(index: Int, lesson: Lesson, onClick: () -> Unit) {
    val typeIcon = when (lesson.type.lowercase()) {
        "vocabulary" -> "🔤"
        "grammar"    -> "📝"
        "listening"  -> "🎧"
        "reading"    -> "📖"
        "quiz"       -> "✏️"
        else         -> "📚"
    }
    val typeColor = when (lesson.type.lowercase()) {
        "vocabulary" -> Color(0xFFEDE9FE)
        "grammar"    -> Color(0xFFD1FAE5)
        "listening"  -> Color(0xFFDBEAFE)
        "reading"    -> Color(0xFFFEF3C7)
        "quiz"       -> Color(0xFFFFE4E6)
        else         -> Color(0xFFF1F5F9)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(if (lesson.isCompleted) PrimaryColor else typeColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (lesson.isCompleted) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            } else {
                Text(text = "$index", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryColor)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = lesson.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                Text(text = typeIcon, fontSize = 11.sp)
                Text(
                    text = " ${lesson.type.replaceFirstChar { it.uppercase() }} • ${lesson.duration_minutes} phút",
                    fontSize = 11.sp,
                    color = Color(0xFF4B5563)
                )
            }
        }

        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(14.dp))
    }
}