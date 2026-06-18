package com.example.dacs3.ui.help

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary

data class FaqItem(
    val question: String,
    val answer: String,
    val category: String
)

val faqList = listOf(
    FaqItem(
        "Làm thế nào để bắt đầu học?",
        "Vào tab Học tập → chọn khoá học phù hợp với trình độ của bạn → bấm Bắt đầu học. Mỗi bài học gồm từ vựng, ngữ pháp và bài kiểm tra.",
        "Học tập"
    ),
    FaqItem(
        "Streak là gì?",
        "Streak là chuỗi ngày học liên tiếp. Mỗi ngày bạn hoàn thành ít nhất 1 bài học, streak sẽ tăng lên 1. Nếu bỏ học 1 ngày, streak sẽ bị reset về 0.",
        "Học tập"
    ),
    FaqItem(
        "Làm sao để xem lại từ vựng đã học?",
        "Vào Học tập → chọn khoá học → chọn bài học → bấm Flashcard để ôn lại từ vựng bất kỳ lúc nào.",
        "Học tập"
    ),
    FaqItem(
        "Tôi có thể mua sách ở đâu?",
        "Vào tab Sách → tìm kiếm hoặc lọc theo danh mục → bấm vào sách muốn mua → bấm Mua ngay hoặc Thêm giỏ hàng.",
        "Mua hàng"
    ),
    FaqItem(
        "Phương thức thanh toán nào được hỗ trợ?",
        "Ứng dụng hỗ trợ 3 phương thức: COD (thanh toán khi nhận hàng), VNPay và Ví MoMo.",
        "Mua hàng"
    ),
    FaqItem(
        "Làm thế nào để theo dõi đơn hàng?",
        "Vào Cá nhân → Đơn hàng của tôi để xem toàn bộ lịch sử và trạng thái đơn hàng.",
        "Mua hàng"
    ),
    FaqItem(
        "Ebook được đọc ở đâu?",
        "Sau khi mua ebook thành công, vào Cá nhân → Sách đã mua → bấm vào sách để đọc ngay trên ứng dụng.",
        "Mua hàng"
    ),
    FaqItem(
        "Làm thế nào để đổi mật khẩu?",
        "Vào Cá nhân → Chỉnh sửa hồ sơ → kéo xuống phần Đổi mật khẩu → nhập mật khẩu hiện tại và mật khẩu mới.",
        "Tài khoản"
    ),
    FaqItem(
        "Tôi quên mật khẩu thì phải làm gì?",
        "Ở màn hình đăng nhập → bấm Quên mật khẩu → nhập email đã đăng ký → kiểm tra hộp thư để nhận link đặt lại mật khẩu.",
        "Tài khoản"
    ),
    FaqItem(
        "Làm sao để tắt thông báo nhắc học?",
        "Vào Cá nhân → Thông báo → tắt tuỳ chọn Nhắc nhở học tập hàng ngày.",
        "Tài khoản"
    ),
)

val faqCategories = listOf("Tất cả", "Học tập", "Mua hàng", "Tài khoản")

@Composable
fun HelpScreen(onBack: () -> Unit = {}) {
    var searchQuery       by remember { mutableStateOf("") }
    var selectedCategory  by remember { mutableStateOf("Tất cả") }
    var expandedIndex     by remember { mutableStateOf<Int?>(null) }

    val filteredFaq = faqList.filter { item ->
        val matchSearch = searchQuery.isEmpty() ||
                item.question.contains(searchQuery, ignoreCase = true) ||
                item.answer.contains(searchQuery, ignoreCase = true)
        val matchCategory = selectedCategory == "Tất cả" || item.category == selectedCategory
        matchSearch && matchCategory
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
                .padding(top = 52.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                    Text(
                        text = "Trợ giúp",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Search bar trong header
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        expandedIndex = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Tìm kiếm câu hỏi...", color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.15f),
                        focusedContainerColor = Color.White.copy(alpha = 0.15f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // ─── Category filter ──────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    faqCategories.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) PrimaryColor else Color.White,
                            modifier = Modifier.clickable {
                                selectedCategory = category
                                expandedIndex = null
                            }
                        ) {
                            Text(
                                text = category,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // ─── FAQ list ─────────────────────────────────
            if (filteredFaq.isEmpty()) {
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
                                text = "Không tìm thấy câu hỏi phù hợp",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "Câu hỏi thường gặp (${filteredFaq.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                items(filteredFaq.indices.toList()) { index ->
                    val item = filteredFaq[index]
                    val isExpanded = expandedIndex == index

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isExpanded) Color.White else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isExpanded) 3.dp else 1.dp
                        )
                    ) {
                        Column {
                            // Câu hỏi
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedIndex = if (isExpanded) null else index
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Category badge
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = PrimaryColor.copy(alpha = 0.1f),
                                    modifier = Modifier.padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = when (item.category) {
                                            "Học tập" -> "📚"
                                            "Mua hàng" -> "🛍️"
                                            "Tài khoản" -> "👤"
                                            else -> "❓"
                                        },
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                                Text(
                                    text = item.question,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp
                                    else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = PrimaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Câu trả lời (có animation)
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                Column {
                                    Divider(color = Color(0xFFF1F5F9))
                                    Text(
                                        text = item.answer,
                                        fontSize = 13.sp,
                                        color = TextSecondary,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(
                                            start = 16.dp, end = 16.dp,
                                            top = 12.dp, bottom = 16.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ─── Liên hệ hỗ trợ ──────────────────────────
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Liên hệ hỗ trợ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(4.dp)) {
                        ContactItem(
                            icon = Icons.Default.Email,
                            title = "Email hỗ trợ",
                            subtitle = "support@englishapp.com",
                            color = Color(0xFF2563EB),
                            bgColor = Color(0xFFDBEAFE),
                            onClick = {}
                        )
                        Divider(
                            modifier = Modifier.padding(start = 70.dp),
                            color = Color(0xFFF1F5F9)
                        )
                        ContactItem(
                            icon = Icons.Default.Phone,
                            title = "Hotline",
                            subtitle = "1800 1234 (Miễn phí, 8h-22h)",
                            color = Color(0xFF059669),
                            bgColor = Color(0xFFD1FAE5),
                            onClick = {}
                        )
                        Divider(
                            modifier = Modifier.padding(start = 70.dp),
                            color = Color(0xFFF1F5F9)
                        )
                        ContactItem(
                            icon = Icons.Default.Chat,
                            title = "Chat trực tiếp",
                            subtitle = "Phản hồi trong vòng 5 phút",
                            color = Color(0xFF7C3AED),
                            bgColor = Color(0xFFEDE9FE),
                            onClick = {}
                        )
                    }
                }
            }

            // ─── Phiên bản app ────────────────────────────
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "EnglishApp v1.0.0 • Cập nhật lần cuối 23/03/2026",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ContactItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    bgColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(bgColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            Text(text = subtitle, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(top = 2.dp))
        }
        Icon(Icons.Default.ArrowForwardIos, contentDescription = null,
            tint = TextSecondary, modifier = Modifier.size(14.dp))
    }
}