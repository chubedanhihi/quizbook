package com.example.dacs3.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.model.Book
import com.example.dacs3.data.model.Course
import com.example.dacs3.data.remote.RetrofitClient
import com.example.dacs3.data.repository.HomeRepository
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.utils.SessionManager
import java.text.NumberFormat
import java.util.Locale

// Các hằng số màu
val Purple100 = Color(0xFFEDE9FE)
val Purple600 = Color(0xFF7C3AED)
val Teal100   = Color(0xFFD1FAE5)
val Teal600   = Color(0xFF059669)
val Amber100  = Color(0xFFFEF3C7)
val Amber600  = Color(0xFFD97706)
val Red600    = Color(0xFFE11D48)

// Hàm helper định dạng tiền tệ (Ví dụ: 150000 -> 150.000 đ)
fun formatPriceVND(price: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(price)
}

// Hàm gán màu giao diện tạm thời dựa theo Level từ cơ sở dữ liệu
fun getColorByLevel(level: String): Color {
    return when (level.uppercase()) {
        "A1" -> Color(0xFFEDE9FE)
        "A2" -> Color(0xFFDBEAFE)
        "B1" -> Color(0xFFD1FAE5)
        else -> Color(0xFFFEF3C7)
    }
}

fun getEmojiByLevel(level: String): String {
    return when (level.uppercase()) {
        "A1" -> "🔤"
        "A2" -> "💬"
        "B1" -> "📝"
        else -> "🎯"
    }
}

@Composable
fun HomeScreen(
    onNavigateToCourse: () -> Unit,
    onNavigateToBook: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userName = sessionManager.getUserName() ?: "Học viên"

    // Khởi tạo ViewModel thủ công (nếu dự án chưa cài DI framework như Hilt)
    val repository = remember { HomeRepository(RetrofitClient.instance) }
    val viewModel = remember { HomeViewModel(repository) }
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is HomeUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        }
        is HomeUiState.Error -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = state.message, color = Red600, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.loadHomeData() }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)) {
                    Text("Thử lại", color = Color.White)
                }
            }
        }
        is HomeUiState.Success -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgColor),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // ─── Header ───────────────────────────────────────
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PrimaryColor)
                            .padding(top = 52.dp, bottom = 28.dp, start = 24.dp, end = 24.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Xin chào! 👋", fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))
                                    Text(text = userName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "H",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "🔥", fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(text = "Chuỗi học liên tiếp", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                                        Text(text = "1 ngày", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "Tiếp tục học →",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.clickable { onNavigateToCourse() }
                                    )
                                }
                            }
                        }
                    }
                }

                // ─── Thống kê nhanh ───────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "📚",
                            value = "${state.courses.size}",
                            label = "Khóa học",
                            bgColor = Purple100,
                            textColor = Purple600
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "✅",
                            value = "0",
                            label = "Quiz đã làm",
                            bgColor = Teal100,
                            textColor = Teal600
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "🛒",
                            value = "${state.books.size}",
                            label = "Tổng số sách",
                            bgColor = Amber100,
                            textColor = Amber600
                        )
                    }
                }

                // ─── Khoá học nổi bật ─────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(title = "Khoá học nổi bật", onSeeAll = { onNavigateToCourse() })
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.courses) { course ->
                            CourseCard(course = course, onClick = { onNavigateToCourse() })
                        }
                    }
                }

                // ─── Sách mới nhất ────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(title = "Sách mới nhất", onSeeAll = { onNavigateToBook() })
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.books) { book ->
                            BookCard(book = book, onClick = { onNavigateToBook() })
                        }
                    }
                }

                // ─── Tiếp tục học ─────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Tiếp tục học",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ContinueLearningCard(onClick = { onNavigateToCourse() })
                }
            }
        }
    }
}

// ─── Sub-components ───────────────────────────────────────

@Composable
private fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(text = "Xem tất cả", fontSize = 13.sp, color = PrimaryColor, modifier = Modifier.clickable { onSeeAll() })
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    value: String,
    label: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = bgColor) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(text = label, fontSize = 10.sp, color = textColor.copy(alpha = 0.7f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun CourseCard(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Header màu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(getColorByLevel(course.level)),
                contentAlignment = Alignment.Center
            ) {
                // 🔥 SỬA TẠI ĐÂY: Lấy trực tiếp Emoji từ thumbnail_url trong SQL
                Text(text = course.thumbnail_url ?: "📚", fontSize = 32.sp)
            }

            // 🔥 SỬA TẠI ĐÂY: Khóa chiều cao 90.dp để các Card khóa học đều tăm tắp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Cấp độ ${course.level}",
                        fontSize = 11.sp,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = course.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1 // Giới hạn 1 dòng để giao diện gọn gàng
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${course.total_lessons} bài học",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = PrimaryColor,
                    trackColor = Purple100
                )
            }
        }
    }
}

@Composable
private fun BookCard(book: Book, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(140.dp) // Giữ nguyên chiều rộng cố định để lướt LazyRow đều nhau
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Phần hiển thị bìa sách ảo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "📗", fontSize = 36.sp)
            }

            // SỬA TẠI ĐÂY: Khóa cứng chiều cao vùng text và đổi cấu trúc sắp xếp thành SpaceBetween
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp) // Đảm bảo đủ khoảng trống cho 2 dòng tên sách + 1 dòng giá tiền
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = book.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 2, // Nếu tên quá dài vượt quá 2 dòng sẽ tự động cắt gọn bằng dấu "..."
                    lineHeight = 17.sp
                )

                // Giá tiền luôn bị đẩy xuống sát đáy Column nhờ Arrangement.SpaceBetween
                Text(
                    text = formatPriceVND(book.price),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryColor
                )
            }
        }
    }
}

@Composable
private fun ContinueLearningCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Purple100), contentAlignment = Alignment.Center) {
                Text(text = "📖", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Từ vựng cơ bản A1", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = "Bài 1 • Chưa bắt đầu", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = PrimaryColor,
                    trackColor = Purple100
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(20.dp))
        }
    }
}