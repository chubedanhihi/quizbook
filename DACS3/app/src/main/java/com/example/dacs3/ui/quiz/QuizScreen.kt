package com.example.dacs3.ui.quiz

import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.remote.ApiService
import com.example.dacs3.data.remote.ProgressRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

val GradientStart = Color(0xFF8A2387)
val GradientMiddle = Color(0xFFE94057)
val GradientEnd = Color(0xFFF27121)
val BgColor = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF64748B)

data class QuizQuestion(
    val id: Int,
    val quiz_id: Int,
    val content: String,
    val options: List<String>,
    val correct_answer: String,
    val type: String,
    val score: Int = 10,
    val explanation: String? = null,
    val level: String? = null
)

// Wrapper object hứng cấu trúc JSON bọc ngoài { success: true, data: [...] } từ server
data class QuizResponse(
    val success: Boolean,
    val data: List<QuizQuestion>
)

@Composable
fun QuizScreen(
    apiService: ApiService,
    lessonId: Int = 1, // Thay thế mặc định từ 101 về 1 cho đồng bộ cấu trúc bảng quizzes mới
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var shuffledQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIdx by remember { mutableStateOf(0) }
    var selectedAns by remember { mutableStateOf<Int?>(null) }
    var isConfirmed by remember { mutableStateOf(false) }
    var correctCount by remember { mutableStateOf(0) }
    var isDone by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableStateOf(45) }
    var isLoading by remember { mutableStateOf(true) }

    var isFlipped by remember { mutableStateOf(false) }
    var hasClickedChuaThuoc by remember { mutableStateOf(false) }

    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 50) }
    DisposableEffect(Unit) { onDispose { toneGenerator.release() } }

    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val speech = TextToSpeech(context) { status ->
            if (status != TextToSpeech.ERROR) {
                isTtsReady = true
            }
        }
        speech.language = Locale.US
        ttsInstance = speech
        onDispose {
            speech.stop()
            speech.shutdown()
        }
    }

    // 🔥 ĐÃ THAY THẾ: Nạp dữ liệu 100% động từ MySQL thông qua trường bọc ngoài .data
    // --- LOAD DỮ LIỆU THUẦN ĐỘNG TỪ MYSQL ---
// --- LOAD DỮ LIỆU THUẦN ĐỘNG TỪ MYSQL ---
    LaunchedEffect(lessonId) {
        try {
            isLoading = true
            val response = apiService.getQuestionsByLesson(lessonId)

            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                // Lấy thẳng mảng dữ liệu từ body đổ vào giao diện
                shuffledQuestions = response.body() ?: emptyList()
                Log.d("QUIZ_FETCH", "Tải thành công ${shuffledQuestions.size} câu hỏi động từ MySQL.")
            } else {
                shuffledQuestions = emptyList()
                Log.d("QUIZ_FETCH", "Mảng câu hỏi trả về từ server bị trống.")
            }
        } catch (e: Exception) {
            shuffledQuestions = emptyList()
            Log.e("QUIZ_ERROR", "Lỗi kết nối API: ${e.message}")
        } finally {
            isLoading = false
        }
    }
    LaunchedEffect(timeLeft, isDone, isLoading) {
        if (!isLoading && !isDone && timeLeft > 0) {
            delay(1000L)
            timeLeft--
        } else if (timeLeft == 0) {
            isDone = true
        }
    }

    LaunchedEffect(currentIdx) {
        isFlipped = false
        hasClickedChuaThuoc = false
        selectedAns = null
        isConfirmed = false
    }

    // --- GIAO DIỆN CHÍNH DIỄN HOẠT ---
    Box(modifier = Modifier.fillMaxSize().background(BgColor)) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = GradientMiddle)
        } else if (shuffledQuestions.isEmpty()) {
            // 🔥 THÊM UI: Giao diện hiển thị lịch sự khi bài học trống dữ liệu câu hỏi trong Database
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = GradientMiddle, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Bài học này hiện tại chưa được cập nhật câu hỏi.\nVui lòng thử lại sau!",
                    textAlign = TextAlign.Center,
                    color = TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = GradientMiddle)) {
                    Text("Quay lại", color = Color.White)
                }
            }
        } else if (isDone) {
            QuizResultScreen(correctCount, shuffledQuestions.size, onBack) {
                scope.launch {
                    try {
                        apiService.updateProgress(ProgressRequest(user_id = 1, quiz_id = lessonId))
                    } catch (e: Exception) {
                        Log.e("PROGRESS_ERROR", "Lỗi cập nhật tiến độ: ${e.message}")
                    }
                }
            }
        } else {
            val currentQ = shuffledQuestions[currentIdx]
            val isFlashcardMode = currentQ.type.trim().lowercase().contains("vocab") || currentQ.content.contains("|")
            val isListeningMode = currentQ.type.trim().lowercase().contains("listen") || currentQ.quiz_id % 100 == 3 || currentQ.quiz_id % 100 == 7

            Scaffold(
                topBar = { QuizHeader(currentIdx, shuffledQuestions.size, timeLeft, onBack) }
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LinearProgressIndicator(
                        progress = { (currentIdx + 1).toFloat() / shuffledQuestions.size },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = GradientMiddle,
                        trackColor = Color(0xFFE2E8F0)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    if (isFlashcardMode) {
                        val parts = currentQ.content.split("|")
                        val englishWord = parts.getOrNull(0)?.trim() ?: currentQ.content
                        val phonetic = parts.getOrNull(1)?.trim() ?: "/.../"

                        val rotation by animateFloatAsState(
                            targetValue = if (isFlipped) 180f else 0f,
                            animationSpec = tween(durationMillis = 400)
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 12 * density
                                }
                                .clickable { isFlipped = !isFlipped },
                            shape = RoundedCornerShape(32.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (rotation <= 90f) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = englishWord,
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = TextStyle(brush = Brush.horizontalGradient(colors = listOf(GradientStart, GradientMiddle))),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(text = phonetic, fontSize = 18.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(20.dp))

                                        IconButton(
                                            onClick = {
                                                if (isTtsReady) {
                                                    ttsInstance?.speak(englishWord, TextToSpeech.QUEUE_FLUSH, null, null)
                                                }
                                            },
                                            modifier = Modifier.size(50.dp).background(GradientMiddle.copy(0.1f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.VolumeUp, null, tint = GradientMiddle, modifier = Modifier.size(24.dp))
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.TouchApp, null, tint = TextSecondary.copy(0.5f), modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Chạm thẻ để xem nghĩa", fontSize = 12.sp, color = TextSecondary.copy(0.6f))
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.graphicsLayer { rotationY = 180f },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Ý NGHĨA CỤM TỪ", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(text = currentQ.correct_answer, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981), textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (!hasClickedChuaThuoc) {
                                Button(
                                    onClick = { isFlipped = true; hasClickedChuaThuoc = true },
                                    modifier = Modifier.weight(1f).height(56.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                                ) {
                                    Icon(Icons.Default.Close, null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("CHƯA BIẾT", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        correctCount++
                                        if (currentIdx < shuffledQuestions.size - 1) currentIdx++ else isDone = true
                                    },
                                    modifier = Modifier.weight(1f).height(56.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Icon(Icons.Default.Check, null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ĐÃ BIẾT", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { if (currentIdx < shuffledQuestions.size - 1) currentIdx++ else isDone = true },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GradientMiddle)
                                ) {
                                    Text("TIẾP THEO", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.ArrowForward, null)
                                }
                            }
                        }
                    } else {
                        QuestionCard(question = currentQ, isListeningMode = isListeningMode, tts = ttsInstance, isTtsReady = isTtsReady)

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            currentQ.options.forEachIndexed { index, option ->
                                val isThisOptionCorrect = option == currentQ.correct_answer

                                OptionItem(
                                    text = option,
                                    index = index,
                                    isSelected = selectedAns == index,
                                    isCorrect = isThisOptionCorrect,
                                    isConfirmed = isConfirmed,
                                    onClick = {
                                        if (!isConfirmed) {
                                            selectedAns = index
                                            isConfirmed = true
                                            if (isThisOptionCorrect) {
                                                correctCount++
                                                toneGenerator.startTone(ToneGenerator.TONE_CDMA_PIP, 150)
                                            } else {
                                                toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 180)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        if (isConfirmed) {
                            Button(
                                onClick = { if (currentIdx < shuffledQuestions.size - 1) currentIdx++ else isDone = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GradientMiddle)
                            ) {
                                Text(if (currentIdx < shuffledQuestions.size - 1) "TIẾP THEO" else "HOÀN THÀNH", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionCard(question: QuizQuestion, isListeningMode: Boolean, tts: TextToSpeech?, isTtsReady: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (isListeningMode) {
                Text("Hãy nghe máy phát âm và chọn nghĩa đúng:", fontSize = 15.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 12.dp))
                IconButton(
                    onClick = {
                        if (isTtsReady) {
                            tts?.speak(question.content, TextToSpeech.QUEUE_FLUSH, null, null)
                        }
                    },
                    modifier = Modifier.size(90.dp).background(GradientMiddle.copy(0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.VolumeUp, null, tint = GradientMiddle, modifier = Modifier.size(44.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                Text(text = question.content, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
            }
        }
    }
}

@Composable
fun OptionItem(text: String, index: Int, isSelected: Boolean, isCorrect: Boolean, isConfirmed: Boolean, onClick: () -> Unit) {
    val borderColor = when {
        !isConfirmed -> if (isSelected) GradientMiddle else Color(0xFFE2E8F0)
        isCorrect -> Color(0xFF10B981)
        isSelected -> Color(0xFFEF4444)
        else -> Color(0xFFE2E8F0)
    }
    val containerColor = if (isConfirmed && isCorrect) Color(0xFFECFDF5) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = !isConfirmed) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(30.dp).background(borderColor.copy(0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = ('A' + index).toString(), fontWeight = FontWeight.Bold, color = borderColor)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, modifier = Modifier.weight(1f), fontSize = 15.sp)
        if (isConfirmed && isCorrect) Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF10B981))
    }
}

@Composable
fun QuizResultScreen(correctCount: Int, total: Int, onBack: () -> Unit, onSaveProgress: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.EmojiEvents, null, tint = GradientMiddle, modifier = Modifier.size(100.dp))
        Text("KẾT QUẢ ÔN TẬP", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = GradientMiddle)
        Spacer(modifier = Modifier.height(16.dp))
        Text("$correctCount / $total", fontSize = 54.sp, fontWeight = FontWeight.Bold, color = GradientStart)
        Text("Câu trả lời đúng", color = TextSecondary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(40.dp))
        Button(onClick = { onSaveProgress(); onBack() }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = GradientMiddle)) {
            Text("QUAY VỀ TRANG CHỦ", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizHeader(idx: Int, total: Int, time: Int, onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text("Bài học ${idx + 1}/$total", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, null) } },
        actions = {
            Surface(color = Color(0xFFF1F5F9), shape = RoundedCornerShape(20.dp)) {
                Text("⏱ ${time}s", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    )
}