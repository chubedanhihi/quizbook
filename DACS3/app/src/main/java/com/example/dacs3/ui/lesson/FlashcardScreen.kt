package com.example.dacs3.ui.lesson

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.ui.auth.BgColor
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary
import java.util.*

// Data class từ vựng (Giữ nguyên)
data class Vocabulary(
    val id: Int,
    val word: String,
    val phonetic: String,
    val meaning: String,
    val example: String,
    val wordType: String
)

// Dữ liệu mẫu (Giữ nguyên)
val sampleVocabularies = listOf(
    Vocabulary(1, "Hello", "/həˈloʊ/", "Xin chào", "Hello, how are you?", "exclamation"),
    Vocabulary(2, "Beautiful", "/ˈbjuːtɪfəl/", "Đẹp", "The flower is beautiful.", "adjective"),
    Vocabulary(3, "Study", "/ˈstʌdi/", "Học tập", "I study English every day.", "verb"),
    Vocabulary(4, "Knowledge", "/ˈnɒlɪdʒ/", "Kiến thức", "Knowledge is power.", "noun"),
    Vocabulary(5, "Ambitious", "/æmˈbɪʃəs/", "Tham vọng", "She is an ambitious person.", "adjective"),
    Vocabulary(6, "Achieve", "/əˈtʃiːv/", "Đạt được", "You can achieve your goals.", "verb"),
)

@Composable
fun FlashcardScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) } // Trạng thái hiện bảng chúc mừng

    // 1. Cấu hình bộ đọc âm thanh (TTS)
    val tts = remember {
        var textToSpeech: TextToSpeech? = null
        textToSpeech = TextToSpeech(context) { status ->
            if (status != TextToSpeech.ERROR) {
                textToSpeech?.language = Locale.US
            }
        }
        textToSpeech
    }

    // Tự động tắt bộ máy đọc khi thoát màn hình để tiết kiệm tài nguyên
    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    var currentIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var knownCount by remember { mutableStateOf(0) }

    val currentCard = sampleVocabularies[currentIndex]
    val progress = (currentIndex + 1).toFloat() / sampleVocabularies.size

    // Animation lật thẻ
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "flip"
    )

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
                .padding(top = 52.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Đóng", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Flashcard từ vựng", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "${currentIndex + 1} / ${sampleVocabularies.size} từ", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            }
            Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.2f)) {
                Text(text = "✓ $knownCount", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = Color(0xFFA78BFA),
            trackColor = PrimaryColor.copy(alpha = 0.3f)
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // ─── Flashcard ───────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                    .clickable { isFlipped = !isFlipped },
                contentAlignment = Alignment.Center
            ) {
                if (rotation <= 90f) {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Surface(shape = RoundedCornerShape(6.dp), color = PrimaryColor.copy(alpha = 0.1f)) {
                                Text(text = currentCard.wordType, fontSize = 12.sp, color = PrimaryColor, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(text = currentCard.word, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
                            Text(text = currentCard.phonetic, fontSize = 18.sp, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
                            Spacer(modifier = Modifier.height(20.dp))

                            // 2. NÚT PHÁT ÂM (Đã gắn TTS)
                            IconButton(
                                onClick = { tts?.speak(currentCard.word, TextToSpeech.QUEUE_FLUSH, null, null) },
                                modifier = Modifier.size(48.dp).background(PrimaryColor.copy(alpha = 0.1f), CircleShape)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Phát âm", tint = PrimaryColor, modifier = Modifier.size(24.dp))
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Text(text = "Nhấn để xem nghĩa", fontSize = 13.sp, color = TextSecondary.copy(alpha = 0.6f))
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(text = currentCard.word, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = currentCard.meaning, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(20.dp))
                            Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.15f), modifier = Modifier.fillMaxWidth()) {
                                Text(text = "\"${currentCard.example}\"", fontSize = 14.sp, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(12.dp), lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ─── Nút Chưa biết / Đã biết (Kèm logic hoàn thành bài học) ─────────────────
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = {
                        isFlipped = false
                        if (currentIndex < sampleVocabularies.size - 1) {
                            currentIndex++
                        } else {
                            showDialog = true // Hiện chúc mừng khi xong từ cuối
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE4E6))
                ) {
                    Text(text = "✗ Chưa biết", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D48))
                }

                Button(
                    onClick = {
                        knownCount++
                        isFlipped = false
                        if (currentIndex < sampleVocabularies.size - 1) {
                            currentIndex++
                        } else {
                            showDialog = true // Hiện chúc mừng khi xong từ cuối
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD1FAE5))
                ) {
                    Text(text = "✓ Đã biết", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                }
            }

            // 3. DIALOG CHÚC MỪNG (Khích lệ khi học xong)
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text(text = "🎉 Xuất sắc!") },
                    text = { Text(text = "Bạn đã hoàn thành bài học hôm nay với $knownCount / ${sampleVocabularies.size} từ vựng đã thuộc. Cố gắng phát huy nhé!") },
                    confirmButton = {
                        Button(onClick = {
                            showDialog = false
                            onBack()
                        }) {
                            Text("Về trang chủ")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nút điều hướng (Giữ nguyên)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (currentIndex > 0) { currentIndex--; isFlipped = false } }, enabled = currentIndex > 0) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Trước", tint = if (currentIndex > 0) PrimaryColor else TextSecondary)
                }
                Text(text = "${currentIndex + 1} / ${sampleVocabularies.size}", fontSize = 14.sp, color = TextSecondary)
                IconButton(onClick = { if (currentIndex < sampleVocabularies.size - 1) { currentIndex++; isFlipped = false } }, enabled = currentIndex < sampleVocabularies.size - 1) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Tiếp", tint = if (currentIndex < sampleVocabularies.size - 1) PrimaryColor else TextSecondary)
                }
            }
        }
    }
}