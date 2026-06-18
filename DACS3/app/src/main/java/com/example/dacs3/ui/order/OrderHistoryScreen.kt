package com.example.dacs3.ui.order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.ui.book.formatPriceVND // 🔥 ĐÃ SỬA: Gọi đúng hàm định dạng tiền tệ mới từ BookScreen

// Data class đơn hàng
data class Order(
    val id: Int,
    val orderCode: String,
    val items: List<OrderItem>,
    val totalAmount: Double, // 🔥 ĐÃ SỬA: Đổi từ Int sang Double để đồng bộ với cơ sở dữ liệu MySQL
    val status: OrderStatus,
    val orderedAt: String,
    val paymentMethod: String
)

data class OrderItem(
    val bookTitle: String,
    val bookEmoji: String,
    val quantity: Int,
    val price: Double // 🔥 ĐÃ SỬA: Đổi sang Double
)

enum class OrderStatus(val label: String, val color: Color, val bgColor: Color) {
    PENDING("Chờ xác nhận", Color(0xFFD97706), Color(0xFFFEF3C7)),
    PAID("Đã thanh toán", Color(0xFF059669), Color(0xFFD1FAE5)),
    SHIPPING("Đang giao", Color(0xFF2563EB), Color(0xFFDBEAFE)),
    DONE("Hoàn thành", Color(0xFF059669), Color(0xFFD1FAE5)),
    CANCELLED("Đã huỷ", Color(0xFFE11D48), Color(0xFFFFE4E6))
}

// Dữ liệu mẫu (Cập nhật giá trị số thực để chạy giả lập không lỗi)
val sampleOrders = listOf(
    Order(
        1, "DACS312345",
        listOf(
            OrderItem("English Grammar in Use", "📗", 1, 150000.0),
            OrderItem("Oxford Word Skills", "📘", 1, 120000.0)
        ),
        270000.0, OrderStatus.DONE, "23/03/2026", "COD"
    ),
    Order(
        2, "DACS367890",
        listOf(OrderItem("IELTS Practice Tests", "📙", 1, 200000.0)),
        200000.0, OrderStatus.SHIPPING, "22/03/2026", "VNPay"
    ),
    Order(
        3, "DACS311111",
        listOf(OrderItem("Speak English Fluently", "📓", 1, 80000.0)),
        80000.0, OrderStatus.PENDING, "21/03/2026", "MoMo"
    ),
    Order(
        4, "DACS399999",
        listOf(OrderItem("Business English", "📒", 2, 180000.0)),
        360000.0, OrderStatus.CANCELLED, "20/03/2026", "COD"
    ),
)

@Composable
fun OrderHistoryScreen(onBack: () -> Unit = {}) {
    var selectedStatus by remember { mutableStateOf<OrderStatus?>(null) }

    val filteredOrders = if (selectedStatus == null) sampleOrders
    else sampleOrders.filter { it.status == selectedStatus }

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
                .padding(top = 52.dp, bottom = 16.dp, start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }
            Text(
                text = "Lịch sử đơn hàng",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${sampleOrders.size} đơn",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        // ─── Filter tabs ──────────────────────────────────
        ScrollableTabRow(
            selectedTabIndex = when (selectedStatus) {
                null -> 0
                OrderStatus.PENDING -> 1
                OrderStatus.PAID -> 2
                OrderStatus.SHIPPING -> 3
                OrderStatus.DONE -> 4
                OrderStatus.CANCELLED -> 5
            },
            containerColor = Color.White,
            contentColor = PrimaryColor,
            edgePadding = 8.dp
        ) {
            Tab(
                selected = selectedStatus == null,
                onClick = { selectedStatus = null },
                text = { Text("Tất cả", fontSize = 12.sp) }
            )
            OrderStatus.entries.forEach { status -> // 🔥 ĐÃ SỬA: Thay thế values() bằng entries theo chuẩn Kotlin mới
                Tab(
                    selected = selectedStatus == status,
                    onClick = { selectedStatus = status },
                    text = { Text(status.label, fontSize = 12.sp) }
                )
            }
        }

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📦", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Chưa có đơn hàng nào",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Hãy mua sách để bắt đầu",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredOrders) { order ->
                    OrderCard(order = order)
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header đơn hàng
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "#${order.orderCode}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = order.orderedAt,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = order.status.bgColor
                ) {
                    Text(
                        text = order.status.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = order.status.color,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Color(0xFFF1F5F9)
            )

            // Danh sách sản phẩm trong hóa đơn
            order.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = item.bookEmoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.bookTitle,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    Text(
                        text = "x${item.quantity}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    // 🔥 ĐÃ SỬA: Chuyển sang hàm định dạng chuỗi Double mới
                    Text(
                        text = formatPriceVND(item.price),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Color(0xFFF1F5F9)
            )

            // Footer tính toán tổng kết tài chính
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Thanh toán: ${order.paymentMethod}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Tổng: ",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        // 🔥 ĐÃ SỬA: Áp dụng hàm formatPriceVND nhận giá trị số thực Double từ database
                        Text(
                            text = formatPriceVND(order.totalAmount),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryColor
                        )
                    }
                }

                // Nút bấm tương tác xử lý hành động dựa theo trạng thái hóa đơn đơn hàng
                when (order.status) {
                    OrderStatus.DONE -> {
                        OutlinedButton(
                            onClick = {},
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(text = "Mua lại", fontSize = 12.sp, color = PrimaryColor)
                        }
                    }
                    OrderStatus.PENDING -> {
                        OutlinedButton(
                            onClick = {},
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFE11D48)
                            )
                        ) {
                            Text(text = "Huỷ đơn", fontSize = 12.sp)
                        }
                    }
                    OrderStatus.SHIPPING -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFDBEAFE)
                        ) {
                            Text(
                                text = "Đang giao hàng",
                                fontSize = 12.sp,
                                color = Color(0xFF2563EB),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}