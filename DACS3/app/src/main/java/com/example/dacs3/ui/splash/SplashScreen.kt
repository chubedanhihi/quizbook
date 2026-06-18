package com.example.dacs3.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.PrimaryColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ─── Splash Screen ────────────────────────────────────────
@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    isLoggedIn: Boolean = false
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    LaunchedEffect(Unit) {
        delay(2000)
        if (isLoggedIn) onNavigateToHome()
        else onNavigateToOnboarding()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "E", fontSize = 52.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "EnglishApp",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Học tiếng Anh mọi lúc mọi nơi",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Loading indicator dưới cùng
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp),
            color = Color.White.copy(alpha = 0.6f),
            strokeWidth = 2.dp
        )
    }
}

// ─── Onboarding Data ──────────────────────────────────────
data class OnboardingPage(
    val emoji: String,
    val title: String,
    val description: String,
    val bgColor: Color
)

val onboardingPages = listOf(
    OnboardingPage(
        "📚",
        "Học tiếng Anh hiệu quả",
        "Hàng trăm bài học từ cơ bản đến nâng cao.\nHọc từ vựng, ngữ pháp, luyện nghe và đọc.",
        Color(0xFF6366F1)
    ),
    OnboardingPage(
        "🃏",
        "Flashcard thông minh",
        "Ghi nhớ từ vựng nhanh hơn với hệ thống\nflashcard lật thẻ trực quan và sinh động.",
        Color(0xFF7C3AED)
    ),
    OnboardingPage(
        "📖",
        "Cửa hàng sách tích hợp",
        "Mua và đọc sách tiếng Anh ngay trong ứng dụng.\nHàng trăm đầu sách chất lượng cao.",
        Color(0xFF0F6E56)
    ),
    OnboardingPage(
        "🏆",
        "Theo dõi tiến độ",
        "Xem lịch sử học tập, điểm kiểm tra\nvà duy trì streak học hàng ngày.",
        Color(0xFF854F0B)
    ),
)

// ─── Onboarding Screen ────────────────────────────────────
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = onboardingPages[page]
            OnboardingPage(item = item)
        }

        // Dots indicator + buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(onboardingPages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 24.dp else 8.dp)
                            .height(8.dp)
                            .background(
                                if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Buttons
            if (pagerState.currentPage < onboardingPages.size - 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinish) {
                        Text(text = "Bỏ qua", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = "Tiếp theo →",
                            color = onboardingPages[pagerState.currentPage].bgColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(
                        text = "Bắt đầu ngay!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = onboardingPages.last().bgColor
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(item: OnboardingPage) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(item.bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 60.dp)
        ) {
            // Emoji icon trong circle
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.emoji, fontSize = 64.sp)
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = item.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = item.description,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}