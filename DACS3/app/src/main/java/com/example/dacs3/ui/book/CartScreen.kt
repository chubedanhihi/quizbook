package com.example.dacs3.ui.book

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.model.CartItem
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import java.text.NumberFormat
import java.util.Locale

// 🔥 ĐÃ THÊM: Hàm helper định dạng tiền tệ quốc tế chuẩn VND để sửa lỗi Unresolved reference
private fun formatCartPriceVND(price: Double): String {
    return try {
        val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        format.format(price)
    } catch (e: Exception) {
        "${price.toLong()} đ"
    }
}

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    onQuantityChange: (CartItem, Int) -> Unit = {_, _ ->},
    onRemoveItem: (CartItem) -> Unit = {},
    onClearAll: () -> Unit = {},
    onBack: () -> Unit = {},
    onCheckout: (List<CartItem>) -> Unit = {}
) {
    // Tính toán tổng tiền dựa trên kiểu số thực Double từ database
    val totalAmount = cartItems.sumOf { it.book.price * it.quantity }

    Box(modifier = Modifier.fillMaxSize().background(BgColor)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ─── Header ───────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryColor)
                    .padding(top = 52.dp, bottom = 16.dp, start = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                }
                Text(
                    text = "Giỏ hàng (${cartItems.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                if (cartItems.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text(text = "Xoá tất cả", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
            }

            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🛒", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Giỏ hàng trống", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(onClick = onBack, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)) {
                            Text(text = "Tiếp tục mua sắm", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cartItems, key = { it.book.id }) { item ->
                        CartItemCard(
                            item = item,
                            onQuantityChange = { qty -> onQuantityChange(item, qty) },
                            onRemove = { onRemoveItem(item) }
                        )
                    }

                    // ─── Tóm tắt hóa đơn ─────────────────
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Tóm tắt đơn hàng", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.padding(bottom = 12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "Tạm tính", fontSize = 13.sp, color = TextSecondary)
                                    Text(text = formatCartPriceVND(totalAmount), fontSize = 13.sp, color = TextPrimary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "Phí vận chuyển", fontSize = 13.sp, color = TextSecondary)
                                    Text(text = "Miễn phí", fontSize = 13.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                                }
                                Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "Tổng cộng", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(text = formatCartPriceVND(totalAmount), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryColor)
                                }
                            }
                        }
                    }
                }

                // ─── Thanh mua hàng cố định ở đáy ────────────────
                Surface(modifier = Modifier.fillMaxWidth(), color = Color.White, tonalElevation = 8.dp) {
                    Button(
                        onClick = { onCheckout(cartItems) },
                        modifier = Modifier.fillMaxWidth().padding(16.dp).height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                    ) {
                        Text(text = "Đặt hàng • ${formatCartPriceVND(totalAmount)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(item: CartItem, onQuantityChange: (Int) -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = when(item.book.category_id) { 1 -> "📗" 2 -> "📘" 3 -> "📙" else -> "📕" }, fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.book.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 2)
                Text(text = item.book.author, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(top = 2.dp))
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = formatCartPriceVND(item.book.price), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryColor, modifier = Modifier.weight(1f))

                    // Chỉ hiển thị nút tăng giảm số lượng nếu không phải là Ebook
                    if (item.book.book_type != "ebook") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { if (item.quantity > 1) onQuantityChange(item.quantity - 1) else onRemove() },
                                modifier = Modifier.size(28.dp).background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            ) {
                                Icon(Icons.Default.Remove, null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = "${item.quantity}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(24.dp)
                            )
                            IconButton(
                                onClick = { onQuantityChange(item.quantity + 1) },
                                modifier = Modifier.size(28.dp).background(PrimaryColor, RoundedCornerShape(6.dp))
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
            }
        }
    }
}