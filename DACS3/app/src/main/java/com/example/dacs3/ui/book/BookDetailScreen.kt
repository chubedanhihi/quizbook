package com.example.dacs3.ui.book

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.dacs3.data.model.Book // 🔥 ĐÃ SỬA: Import đúng Model Book từ data layer
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BookDetailScreen(
    book: Book, // Sử dụng cấu trúc thực tế từ cơ sở dữ liệu dacs3_db
    onBack: () -> Unit = {},
    onAddToCart: (Book) -> Unit = {},
    onBuyNow: (Book) -> Unit = {}
) {
    // 🔥 ĐÃ SỬA: Xử lý an toàn trường original_price kiểu Double từ SQL
    val originalPriceVal = book.original_price ?: book.price
    val discount = if (originalPriceVal > book.price) {
        (((originalPriceVal - book.price) / originalPriceVal) * 100).toInt()
    } else 0

    var isWishlisted by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BgColor)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ─── Header ảnh bìa ───────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        // Tự động map màu nền dịu mắt theo ID danh mục của SQL để thay thế book.color cũ
                        .background(
                            when (book.category_id) {
                                1 -> Color(0xFFD1FAE5) // Ngữ pháp - Xanh lá nhạt
                                2 -> Color(0xFFDBEAFE) // Từ vựng - Xanh dương nhạt
                                3 -> Color(0xFFFEF3C7) // Luyện thi - Vàng nhạt
                                else -> Color(0xFFEDE9FE) // Giao tiếp - Tím nhạt
                            }
                        )
                ) {
                    // Nút Quay lại
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(top = 52.dp, start = 12.dp)
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.85f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = TextPrimary)
                    }

                    // Nút Yêu thích
                    IconButton(
                        onClick = { isWishlisted = !isWishlisted },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 52.dp, end = 12.dp)
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.85f), CircleShape)
                    ) {
                        Icon(
                            if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isWishlisted) Color(0xFFE11D48) else TextSecondary
                        )
                    }

                    // 🔥 ĐÃ SỬA: Tự động hiển thị Emoji sinh động bám sát theo danh mục ID trong database
                    Text(
                        text = when (book.category_id) {
                            1 -> "📗"
                            2 -> "📘"
                            3 -> "📙"
                            else -> "📕"
                        },
                        fontSize = 80.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    // Ebook badge
                    if (book.book_type == "ebook") {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryColor
                        ) {
                            Text(
                                text = "📱 Ebook",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // ─── Thông tin sách ───────────────────────────
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = book.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Tác giả: ${book.author}",
                            fontSize = 14.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Rating ngôi sao ảo dựa trên avg_rating thực tế của SQL
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(5) { i ->
                                Icon(
                                    if (i < book.avg_rating.toInt()) Icons.Default.Star
                                    else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${book.avg_rating} (Điểm đánh giá hệ thống)",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(14.dp))

                        // Khối hiển thị Giá (Sử dụng hàm format tiền tệ quốc gia chuyên nghiệp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatPriceVND(book.price),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                            if (discount > 0 && book.original_price != null) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = formatPriceVND(book.original_price),
                                    fontSize = 14.sp,
                                    color = TextSecondary,
                                    style = androidx.compose.ui.text.TextStyle(
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFFFE4E6)
                                ) {
                                    Text(
                                        text = "-$discount%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE11D48),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ─── Thông tin chi tiết bảng thông số ─────────
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Thông tin sách",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        // 🔥 ĐÃ SỬA: Ánh xạ chuẩn từ mã category_id trong SQL sang chuỗi tên danh mục trực quan
                        val categoryName = when (book.category_id) {
                            1 -> "Ngữ pháp"
                            2 -> "Từ vựng"
                            3 -> "Luyện thi"
                            4 -> "Giao tiếp"
                            else -> "Tài liệu học tập"
                        }
                        InfoRow(label = "Thể loại", value = categoryName)
                        InfoRow(label = "Định dạng", value = if (book.book_type == "ebook") "Sách điện tử (Ebook)" else "Sách giấy")
                        InfoRow(label = "Nhà xuất bản", value = book.publisher ?: "Đang cập nhật")
                        InfoRow(label = "Kho khả dụng", value = "${book.stock} cuốn")
                    }
                }
            }

            // ─── Mô tả nội dung chi tiết ──────────────────
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Mô tả sách",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        // 🔥 ĐÃ SỬA: Đổ trường mô tả text động từ MySQL vào giao diện thay vì fix cứng chuỗi cũ
                        Text(
                            text = book.description ?: "Chưa có mô tả chi tiết cho cuốn sách này từ nhà xuất bản.",
                            fontSize = 14.sp,
                            color = TextSecondary,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }

        // ─── Bottom action bar hành động ──────────────────
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onAddToCart(book) },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryColor)
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Thêm giỏ hàng", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onBuyNow(book) },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                Text(
                    text = "Mua ngay",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = TextSecondary)
        Text(text = value, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}