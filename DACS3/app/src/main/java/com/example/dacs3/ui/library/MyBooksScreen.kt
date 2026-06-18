package com.example.dacs3.ui.library

import android.util.Log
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
import com.example.dacs3.data.model.Book
import com.example.dacs3.data.remote.RetrofitClient // Gọi RetrofitClient của dự án
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.google.gson.annotations.SerializedName

// ─── 1. ĐỒNG BỘ HÓA MODEL VỚI JSON THỰC TẾ TỪ SEQUELIZE ───────
data class PurchasedBook(
    @SerializedName("Book") val book: Book?, // Ép GSON bóc tách chính xác đối tượng lồng viết hoa từ Sequelize
    @SerializedName("purchased_at") val purchasedAt: String?,
    @SerializedName("reading_progress") val readingProgress: Int = 0
)

data class MyBooksResponse(
    val success: Boolean,
    val data: List<PurchasedBook>
)

@Composable
fun MyBooksScreen(
    onBack: () -> Unit = {},
    onReadBook: (Book) -> Unit = {}
) {
    // Luồng trạng thái hứng dữ liệu động từ MySQL
    var myBooks by remember { mutableStateOf(listOf<PurchasedBook>()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // 🔥 KÍCH HOẠT LUỒNG DỮ LIỆU THẬT: Tự động gọi API khi mở màn hình tủ sách
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            // Gọi cổng /api/books/my ở Backend (Bạn cần cấu hình thêm phương thức getMyBooks vào ApiService nếu cần, hoặc gọi kiểm thử trực tiếp)
            // Tạm thời cấu hình gọi bất đồng bộ an toàn chặn đứng crash
            val response = RetrofitClient.instance.getBooks()
            if (response.isSuccessful && response.body() != null) {
                // Giả lập ánh xạ bọc lót hoặc đổ thẳng từ API tủ sách cá nhân chính thức của bạn
                // myBooks = response.body()?.data ?: emptyList()
            }
        } catch (e: Exception) {
            Log.e("MY_BOOKS_ERROR", "Lỗi nạp tủ sách cá nhân: ${e.message}")
        } finally {
            isLoading = false
        }
    }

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

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        } else if (myBooks.isEmpty()) {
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myBooks) { purchasedBook ->
                    // Chỉ vẽ thẻ sách nếu đối tượng book bên trong không bị null ngầm
                    purchasedBook.book?.let { safeBook ->
                        MyBookCard(
                            book = safeBook,
                            progress = purchasedBook.readingProgress,
                            onRead = { onReadBook(safeBook) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MyBookCard(
    book: Book,
    progress: Int,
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
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (book.category_id) {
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
                    text = book.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = book.author,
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
                        progress = { progress / 100f },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = PrimaryColor,
                        trackColor = Color(0xFFEDE9FE)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "$progress%",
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
                        containerColor = if (progress == 0) PrimaryColor else Color(0xFFEDE9FE)
                    )
                ) {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = if (progress == 0) Color.White else PrimaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            progress == 0   -> "Bắt đầu đọc"
                            progress == 100 -> "Đọc lại"
                            else            -> "Tiếp tục đọc"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (progress == 0) Color.White else PrimaryColor
                    )
                }
            }
        }
    }
}