package com.example.dacs3.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.model.Book // 🔥 ĐÃ SỬA: Import chuẩn Model Book từ data layer
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary

// Cấu trúc sách đã mua bao bọc thực thể Book động từ database
data class PurchasedBook(
    val book: Book,
    val purchasedAt: String,
    val readingProgress: Int = 0
)

@Composable
fun MyBooksScreen(
    onBack: () -> Unit = {},
    onReadBook: (Book) -> Unit = {}
) {
    // Tạo danh sách trống giả định để test giao diện trước khi kết nối API lịch sử mua hàng
    val myBooks by remember { mutableStateOf(listOf<PurchasedBook>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // ─── Header ───────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryColor)
                .padding(top = 52.dp, bottom = 16.dp, start = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
            }
            Text(
                text = "Tủ sách của tôi",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (myBooks.isEmpty()) {
            // Giao diện hiển thị khi chưa sở hữu cuốn sách nào
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "📚", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Bạn chưa sở hữu cuốn sách nào",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        } else {
            // Danh sách sách đã mua thực tế
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myBooks) { purchasedBook ->
                    MyBookCard(
                        purchasedBook = purchasedBook,
                        onRead = { onReadBook(purchasedBook.book) }
                    )
                }
            }
        }
    }
}

@Composable
fun MyBookCard(
    purchasedBook: PurchasedBook,
    onRead: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRead() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            // Hiển thị Emoji đại diện sinh động bám sát theo danh mục khóa ngoại của SQL giống các màn hình khác
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (purchasedBook.book.category_id) {
                        1 -> "📗"
                        2 -> "📘"
                        3 -> "📙"
                        else -> "📕"
                    },
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = purchasedBook.book.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = purchasedBook.book.author,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Thanh tiến độ đọc sách (Progress Bar)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { purchasedBook.readingProgress / 100f },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = PrimaryColor,
                        trackColor = Color(0xFFEDE9FE)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${purchasedBook.readingProgress}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                // Nút bấm tương tác đọc sách
                Button(
                    onClick = onRead,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (purchasedBook.readingProgress == 0)
                            PrimaryColor else Color(0xFFEDE9FE)
                    )
                ) {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = if (purchasedBook.readingProgress == 0) Color.White else PrimaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            purchasedBook.readingProgress == 0    -> "Bắt đầu đọc"
                            purchasedBook.readingProgress == 100  -> "Đọc lại"
                            else                                   -> "Tiếp tục đọc"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (purchasedBook.readingProgress == 0) Color.White else PrimaryColor
                    )
                }
            }
        }
    }
}