package com.example.dacs3.ui.book

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.model.Book
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import java.text.NumberFormat
import java.util.Locale

// Danh mục hiển thị tương ứng ID trong database dacs3_db
val bookCategories = listOf("Tất cả", "Từ vựng", "Ngữ pháp", "Luyện thi", "Giao tiếp", "Ebook")

// Hàm helper định dạng tiền tệ quốc tế chuẩn VND từ kiểu số Double trong SQL
fun formatPriceVND(price: Double): String {
    return try {
        val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        format.format(price)
    } catch (e: Exception) {
        "${price.toLong()} đ"
    }
}

@Composable
fun BookScreen(
    onBookClick: (Book) -> Unit = {},
    cartCount: Int = 0,
    onCartClick: () -> Unit = {},
    onAddToCart: (Book) -> Unit = {},
    viewModel: BookViewModel = androidx.lifecycle.viewmodel.compose.viewModel() // Đảm bảo gọi đúng ViewModel động
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }

    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is BookUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        }
        is BookUiState.Error -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = state.message, color = Color(0xFFE11D48), fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.fetchBooks() }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)) {
                    Text("Thử lại", color = Color.White)
                }
            }
        }
        is BookUiState.Success -> {
            val filteredBooks = state.books.filter { book ->
                val matchSearch = searchQuery.isEmpty() ||
                        book.title.contains(searchQuery, ignoreCase = true) ||
                        book.author.contains(searchQuery, ignoreCase = true)

                val matchCategory = when (selectedCategory) {
                    "Tất cả" -> true
                    "Ngữ pháp" -> book.category_id == 1
                    "Từ vựng" -> book.category_id == 2
                    "Luyện thi" -> book.category_id == 3
                    "Giao tiếp" -> book.category_id == 4
                    "Ebook" -> book.book_type == "ebook"
                    else -> true
                }
                matchSearch && matchCategory
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgColor)
            ) {
                // ─── Header ───────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryColor)
                        .padding(top = 52.dp, bottom = 16.dp, start = 24.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cửa hàng sách",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${filteredBooks.size} đầu sách tìm thấy",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge { Text(text = cartCount.toString()) }
                            }
                        }
                    ) {
                        IconButton(onClick = onCartClick) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Giỏ hàng",
                                tint = Color.White
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Search Input
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            placeholder = { Text("Tìm sách, tác giả...", color = TextSecondary) },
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

                    // Category filter Row
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            items(bookCategories) { category ->
                                val isSelected = selectedCategory == category
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) PrimaryColor else Color.White,
                                    modifier = Modifier.clickable { selectedCategory = category }
                                ) {
                                    Text(
                                        text = category,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Dynamic Book List
                    items(filteredBooks) { book ->
                        BookCard(
                            book = book,
                            onClick = {
                                // 🔥 BỌC LÓT AN TOÀN CHÍ MẠNG: Tránh crash văng app khi click chuyển màn hình
                                try {
                                    onBookClick(book)
                                } catch(e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            onAddToCart = {
                                try {
                                    onAddToCart(book)
                                } catch(e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookCard(book: Book, onClick: () -> Unit, onAddToCart: () -> Unit) {
    val original = book.original_price ?: book.price
    val discount = if (original > book.price) {
        (((original - book.price) / original) * 100).toInt()
    } else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(85.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                val bookEmoji = when (book.category_id) {
                    1 -> "📗"
                    2 -> "📘"
                    3 -> "📙"
                    else -> "📕"
                }
                Text(text = bookEmoji, fontSize = 34.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = book.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (book.book_type == "ebook") Color(0xFFEDE9FE) else Color(0xFFD1FAE5)
                    ) {
                        Text(
                            text = if (book.book_type == "ebook") "Ebook" else "Sách giấy",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (book.book_type == "ebook") PrimaryColor else Color(0xFF059669),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = book.author,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(text = "⭐", fontSize = 11.sp)
                    Text(
                        text = " ${book.avg_rating}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatPriceVND(book.price),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (discount > 0) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFFFE4E6)
                        ) {
                            Text(
                                text = "-$discount%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE11D48),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onAddToCart,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = "+ Giỏ hàng",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}