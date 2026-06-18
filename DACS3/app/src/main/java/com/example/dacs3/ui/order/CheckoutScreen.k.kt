package com.example.dacs3.ui.order

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.model.CartItem // 🔥 ĐÃ SỬA: Import chuẩn Model dùng chung
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.ui.book.formatPriceVND // 🔥 ĐÃ SỬA: Gọi dùng chung hàm định dạng VND bên BookScreen

data class PaymentMethod(
    val id: String,
    val name: String,
    val icon: String,
    val description: String
)

val paymentMethods = listOf(
    PaymentMethod("cod", "Thanh toán khi nhận hàng", "💵", "COD - Trả tiền mặt khi nhận"),
    PaymentMethod("vnpay", "VNPay", "🏦", "Thanh toán qua VNPay"),
    PaymentMethod("momo", "Ví MoMo", "💜", "Thanh toán qua MoMo"),
)

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    onBack: () -> Unit = {},
    onOrderSuccess: () -> Unit = {}
) {
    var fullName       by remember { mutableStateOf("") }
    var phone          by remember { mutableStateOf("") }
    var address        by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("cod") }
    var isOrdering     by remember { mutableStateOf(false) }
    var showSuccess    by remember { mutableStateOf(false) }

    // Tính toán tổng tiền dựa trên kiểu số thực Double từ database
    val totalAmount = cartItems.sumOf { it.book.price * it.quantity }

    if (showSuccess) {
        OrderSuccessScreen(
            orderCode = "DACS3${System.currentTimeMillis() % 100000}",
            totalAmount = totalAmount,
            onBack = onOrderSuccess
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(BgColor)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ─── Header ───────────────────────────────────
            item {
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
                        text = "Xác nhận đơn hàng",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // ─── Địa chỉ giao hàng ────────────────────────
            item {
                SectionCard(title = "Thông tin giao hàng") {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Họ và tên") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = outlinedColors(),
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSecondary) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Số điện thoại") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = outlinedColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = TextSecondary) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Địa chỉ nhận hàng") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = outlinedColors(),
                        minLines = 2,
                        leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = TextSecondary) }
                    )
                }
            }

            // ─── Phương thức thanh toán ───────────────────
            item {
                SectionCard(title = "Phương thức thanh toán") {
                    paymentMethods.forEach { method ->
                        val isSelected = selectedMethod == method.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) PrimaryColor else Color(0xFFE5E7EB),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .background(
                                    if (isSelected) PrimaryColor.copy(alpha = 0.05f) else Color.White,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedMethod = method.id }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = method.icon, fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = method.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = method.description,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedMethod = method.id },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryColor)
                            )
                        }
                    }
                }
            }

            // ─── Danh sách sản phẩm ───────────────────────
            item {
                SectionCard(title = "Sản phẩm (${cartItems.size})") {
                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 🔥 ĐÃ SỬA: Map Emoji theo danh mục ID động từ cơ sở dữ liệu thay thế book.emoji cũ
                            Text(
                                text = when (item.book.category_id) {
                                    1 -> "📗"
                                    2 -> "📘"
                                    3 -> "📙"
                                    else -> "📕"
                                },
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.book.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "x${item.quantity}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            // 🔥 ĐÃ SỬA: Áp dụng hàm format tiền tệ Double chuẩn hóa mới
                            Text(
                                text = formatPriceVND(item.book.price * item.quantity),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                        }
                    }

                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tổng cộng",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = formatPriceVND(totalAmount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryColor
                        )
                    }
                }
            }
        }

        // ─── Nút đặt hàng cố định chân trang ──────────────────
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Button(
                onClick = {
                    isOrdering = true
                    showSuccess = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                enabled = !isOrdering
            ) {
                if (isOrdering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Đặt hàng • ${formatPriceVND(totalAmount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(orderCode: String, totalAmount: Double, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🎉", fontSize = 72.sp)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Đặt hàng thành công!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Cảm ơn bạn đã mua hàng",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Mã đơn hàng", fontSize = 13.sp, color = TextSecondary)
                Text(
                    text = "#$orderCode",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryColor,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Tổng tiền", fontSize = 14.sp, color = TextSecondary)
                    Text(
                        text = formatPriceVND(totalAmount),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Trạng thái", fontSize = 14.sp, color = TextSecondary)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFD1FAE5)
                    ) {
                        Text(
                            text = "✓ Đã xác nhận",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
        ) {
            Text(
                text = "Về trang chủ",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ─── Helper composables ───────────────────────────────────

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun outlinedColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryColor,
    unfocusedBorderColor = Color(0xFFE5E7EB)
)