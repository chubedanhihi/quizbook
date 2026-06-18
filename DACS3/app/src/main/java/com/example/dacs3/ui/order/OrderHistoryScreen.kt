package com.example.dacs3.ui.order

import android.util.Log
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import com.example.dacs3.ui.book.formatPriceVND
import com.example.dacs3.utils.SessionManager
import com.google.gson.annotations.SerializedName

// Model Đơn hàng thực tế ánh xạ khớp 100% với JSON trả về từ Sequelize Backend
data class Order(
    @SerializedName("id") val id: Int,
    @SerializedName("order_code") val orderCode: String,
    @SerializedName("total_amount") val totalAmount: Double,
    @SerializedName("status") val statusStr: String,
    @SerializedName("ordered_at") val orderedAt: String?,
    @SerializedName("note") val paymentMethod: String?,
    @SerializedName("OrderItems") val items: List<OrderItem>? = emptyList()
) {
    // Getter thông minh tự động ép chuỗi String trạng thái từ MySQL về Enum tương ứng ở UI
    val status: OrderStatus
        get() = when(statusStr.trim().lowercase()) {
            "pending" -> OrderStatus.PENDING
            "paid" -> OrderStatus.PAID
            "shipping" -> OrderStatus.SHIPPING
            "done" -> OrderStatus.DONE
            else -> OrderStatus.CANCELLED
        }
}

data class OrderItem(
    @SerializedName("title") val bookTitle: String,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unit_price") val price: Double
) {
    val bookEmoji: String
        get() = when(categoryId) { 1 -> "📗" 2 -> "📘" 3 -> "📙" else -> "📕" }
}

enum class OrderStatus(val label: String, val color: Color, val bgColor: Color) {
    PENDING("Chờ xác nhận", Color(0xFFD97706), Color(0xFFFEF3C7)),
    PAID("Đã thanh toán", Color(0xFF059669), Color(0xFFD1FAE5)),
    SHIPPING("Đang giao", Color(0xFF2563EB), Color(0xFFDBEAFE)),
    DONE("Hoàn thành", Color(0xFF059669), Color(0xFFD1FAE5)),
    CANCELLED("Đã huỷ", Color(0xFFE11D48), Color(0xFFFFE4E6))
}

@Composable
fun OrderHistoryScreen(onBack: () -> Unit = {}) {
    var selectedStatus by remember { mutableStateOf<OrderStatus?>(null) }

    // 🔥 DỮ LIỆU ĐỘNG THỰC TẾ: Đọc mảng đơn hàng từ cơ sở dữ liệu
    var ordersList by remember { mutableStateOf(listOf<Order>()) }
    var isLoading by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    // Tự động gọi API bốc lịch sử đơn hàng thực tế dưới MySQL khi khởi chạy
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            val token = "Bearer ${sessionManager.getToken()}"
            val response = com.example.dacs3.data.remote.RetrofitClient.instance.getOrderHistory(token)
            if (response.isSuccessful && response.body() != null) {
                ordersList = response.body()!!.data
            }
        } catch (e: Exception) {
            Log.e("ORDER_HISTORY_ERROR", "Lỗi nạp lịch sử đơn hàng: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    val filteredOrders = if (selectedStatus == null) ordersList
    else ordersList.filter { it.status == selectedStatus }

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
                text = "${filteredOrders.size} đơn",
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
            OrderStatus.entries.forEach { status ->
                Tab(
                    selected = selectedStatus == status,
                    onClick = { selectedStatus = status },
                    text = { Text(status.label, fontSize = 12.sp) }
                )
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        } else if (filteredOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                        text = order.orderedAt ?: "Đang cập nhật",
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

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

            order.items?.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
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
                    Text(
                        text = formatPriceVND(item.price),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Thanh toán: ${order.paymentMethod ?: "COD"}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Tổng: ", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = formatPriceVND(order.totalAmount),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryColor
                        )
                    }
                }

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
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE11D48))
                        ) {
                            Text(text = "Huỷ đơn", fontSize = 12.sp)
                        }
                    }
                    OrderStatus.SHIPPING -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFDBEAFE)) {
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