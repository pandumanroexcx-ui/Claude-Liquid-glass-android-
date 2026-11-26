package com.panz.glassclaude

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                GlassChatScreen()
            }
        }
    }
}

data class ChatMessage(val text: String, val fromUser: Boolean)

@Composable
fun GlassChatScreen() {
    val messages = remember {
        mutableStateListOf(ChatMessage("Halo! Ini contoh tampilan liquid glass.", false))
    }
    var input by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize().background(Color(0xFF0E0E16))) {
        // Lapisan latar: gradient yang di-blur supaya kaca punya sesuatu untuk "dibiaskan"
        Box(
            Modifier
                .fillMaxSize()
                .blur(80.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF6A5ACD), Color(0xFFFF7EB3), Color(0xFF2EC4B6))
                    )
                )
        )

        // Lapisan konten: tidak di-blur, hanya ditaruh di atas latar
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg -> GlassBubble(msg) }
            }

            Spacer(Modifier.height(12.dp))

            GlassInputBar(
                value = input,
                onValueChange = { input = it },
                onSend = {
                    if (input.isBlank()) return@GlassInputBar
                    messages.add(ChatMessage(input.trim(), true))
                    messages.add(ChatMessage("(Balasan dummy, sambungkan API di sini)", false))
                    input = ""
                }
            )
        }
    }
}

@Composable
fun GlassBubble(msg: ChatMessage) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.fromUser) Alignment.End else Alignment.Start
    ) {
        Box(
            Modifier
                .widthIn(max = 300.dp)
                .glass(RoundedCornerShape(20.dp), alpha = 0.14f)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(msg.text, color = Color.White, fontSize = 15.sp)
        }
    }
}

@Composable
fun GlassInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(28.dp), alpha = 0.16f)
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
            if (value.isEmpty()) {
                Text("Tulis pesan...", color = Color.White.copy(alpha = 0.5f), fontSize = 16.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth()
            )
        }
        IconButton(onClick = onSend) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim", tint = Color.White)
        }
    }
}

// Efek kaca: fill putih transparan + border gradasi tipis (highlight di pinggir)
fun Modifier.glass(shape: Shape, alpha: Float = 0.12f): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = alpha))
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f))
        ),
        shape = shape
    )
