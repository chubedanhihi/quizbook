package com.example.dacs3.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dacs3.data.model.Book // 🔥 ĐÃ SỬA: Import đúng Model Book từ data layer hệ thống
import com.example.dacs3.ui.auth.PrimaryColor
import com.example.dacs3.ui.auth.TextPrimary
import com.example.dacs3.ui.auth.TextSecondary

// Nội dung sách mẫu
val sampleBookContent = listOf(
    "Chapter 1: Introduction to English Grammar" to """
English grammar is the set of structural rules of the English language. This includes the structure of words, phrases, clauses, sentences, and whole texts.

Grammar rules help us communicate clearly and effectively. When we understand the basic rules, we can express our thoughts more precisely and be better understood by others.

The English language has evolved over centuries, borrowing words and structures from Latin, French, German, and many other languages. This rich history makes English both fascinating and sometimes challenging to learn.
    """.trimIndent(),

    "Chapter 2: Parts of Speech" to """
There are eight main parts of speech in English:

1. Nouns - words that name people, places, things, or ideas
   Example: book, London, happiness

2. Pronouns - words that replace nouns
   Example: he, she, it, they

3. Verbs - words that show action or state of being
   Example: run, is, think

4. Adjectives - words that describe nouns
   Example: beautiful, tall, interesting

5. Adverbs - words that modify verbs, adjectives, or other adverbs
   Example: quickly, very, well

6. Prepositions - words that show relationships between nouns
   Example: in, on, at, under

7. Conjunctions - words that join words or groups of words
   Example: and, but, or, because

8. Interjections - words that express emotion
   Example: Oh! Wow! Ouch!
    """.trimIndent(),

    "Chapter 3: Sentence Structure" to """
A sentence is a group of words that expresses a complete thought. Every sentence must have two basic parts: a subject and a predicate.

The subject tells us who or what the sentence is about. The predicate tells us what the subject does or is.

Example: The student (subject) reads books every day (predicate).

Types of sentences:
• Simple sentence: contains one independent clause
• Compound sentence: contains two or more independent clauses
• Complex sentence: contains one independent clause and one or more dependent clauses
• Compound-complex sentence: contains two or more independent clauses and one or more dependent clauses

Understanding sentence structure is fundamental to writing clearly and expressing your ideas effectively in English.
    """.trimIndent(),
)

@Composable
fun EbookReaderScreen(
    book: Book,
    onBack: () -> Unit = {}
) {
    var showControls    by remember { mutableStateOf(true) }
    var currentChapter  by remember { mutableStateOf(0) }
    var fontSize        by remember { mutableStateOf(16) }
    var showSettings    by remember { mutableStateOf(false) }
    var isDarkMode      by remember { mutableStateOf(false) }

    val bgColor   = if (isDarkMode) Color(0xFF1A1A2E) else Color(0xFFFAF8F4)
    val textColor = if (isDarkMode) Color(0xFFE8E6E0) else Color(0xFF2D2D2D)

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {

        // ─── Nội dung sách ────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .clickable { showControls = !showControls }
                .padding(
                    top = if (showControls) 80.dp else 24.dp,
                    bottom = if (showControls) 80.dp else 24.dp,
                    start = 24.dp,
                    end = 24.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Tên chương
                Text(
                    text = sampleBookContent[currentChapter].first,
                    fontSize = (fontSize + 4).sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryColor,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                // Nội dung chương
                Text(
                    text = sampleBookContent[currentChapter].second,
                    fontSize = fontSize.sp,
                    color = textColor,
                    lineHeight = (fontSize * 1.7).sp,
                    fontFamily = FontFamily.Serif
                )
            }

            // Nút điều hướng chương
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentChapter > 0) {
                        OutlinedButton(
                            onClick = { currentChapter-- },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chương trước", fontSize = 13.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (currentChapter < sampleBookContent.size - 1) {
                        Button(
                            onClick = { currentChapter++ },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                        ) {
                            Text("Chương tiếp", fontSize = 13.sp, color = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // ─── Top bar điều khiển ───────────────────────────
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDarkMode) Color(0xFF16213E) else Color.White)
                    .padding(top = 52.dp, bottom = 12.dp, start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = if (isDarkMode) Color.White else TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color.White else TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${currentChapter + 1}/${sampleBookContent.size} chương",
                        fontSize = 12.sp,
                        color = if (isDarkMode) Color.White.copy(0.6f) else TextSecondary
                    )
                }
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(Icons.Default.Settings, null, tint = if (isDarkMode) Color.White else TextPrimary)
                }
            }
        }

        // ─── Bottom tiến trình ────────────────────────────
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDarkMode) Color(0xFF16213E) else Color.White)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                val progress = (currentChapter + 1).toFloat() / sampleBookContent.size
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = PrimaryColor,
                    trackColor = Color(0xFFE5E7EB)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Chương ${currentChapter + 1}/${sampleBookContent.size}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "${(progress * 100).toInt()}% hoàn thành",
                        fontSize = 11.sp,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ─── Settings panel ───────────────────────────────
        if (showSettings) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable { showSettings = false }
            )
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF16213E) else Color.White
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Cài đặt đọc sách",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color.White else TextPrimary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Điều chỉnh cỡ chữ
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cỡ chữ",
                            fontSize = 14.sp,
                            color = if (isDarkMode) Color.White else TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = { if (fontSize > 12) fontSize -= 2 },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFF1F5F9), CircleShape)
                            ) {
                                Text("A", fontSize = 12.sp, color = TextPrimary)
                            }
                            Text(
                                text = "${fontSize}sp",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                            IconButton(
                                onClick = { if (fontSize < 24) fontSize += 2 },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFF1F5F9), CircleShape)
                            ) {
                                Text("A", fontSize = 18.sp, color = TextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Chế độ tối (Dark mode)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Chế độ tối",
                            fontSize = 14.sp,
                            color = if (isDarkMode) Color.White else TextPrimary
                        )
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { isDarkMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}