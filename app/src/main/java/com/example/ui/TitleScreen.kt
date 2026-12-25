package com.example.gachasim.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class TwinkleStar(val x: Float, val y: Float, val r: Float, val speed: Int, val phase: Float)

/** 主畫面：點擊任意處進入卡池，右下角可開圖鑑 */
@Composable
fun TitleScreen(
    collectedText: String,
    onEnter: () -> Unit,
    onOpenCodex: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "title")
    val hint by inf.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "hint"
    )
    val glow by inf.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "glow"
    )
    val drift by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "drift"
    )
    val stars = remember {
        val rnd = Random(11)
        List(90) {
            TwinkleStar(rnd.nextFloat(), rnd.nextFloat(), 0.6f + rnd.nextFloat() * 1.8f, 1 + rnd.nextInt(3), rnd.nextFloat() * 6.28f)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1030), Color(0xFF2A2F66), Color(0xFF4A3B6B))))
            .pointerInput(Unit) { detectTapGestures { onEnter() } }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val rad = size.height * 0.9f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFC857).copy(alpha = 0.35f * glow), Color.Transparent),
                    center = center,
                    radius = rad
                ),
                radius = rad,
                center = center
            )
            stars.forEach { s ->
                val tw = 0.5f + 0.5f * sin(drift * 2f * PI.toFloat() * s.speed + s.phase)
                drawCircle(
                    Color.White.copy(alpha = 0.25f + 0.65f * tw),
                    s.r.dp.toPx(),
                    Offset(s.x * size.width, s.y * size.height)
                )
            }
        }

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "\"猿神\"",
                style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF1C2), Color(0xFFFFB13B))),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    shadow = Shadow(Color(0x99000000), Offset(0f, 6f), 14f)
                )
            )
            Text(
                "抽卡模擬器",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 10.sp,
                    shadow = Shadow(Color(0x99000000), Offset(0f, 4f), 10f)
                )
            )
        }

        Box(Modifier.fillMaxSize().displayCutoutPadding()) {
            Text(
                "點擊畫面進入卡池",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .graphicsLayer { alpha = hint },
                color = Color.White,
                fontSize = 18.sp
            )
            OutlinedButton(
                onClick = onOpenCodex,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Text("圖鑑  $collectedText") }
            Text(
                "非官方模擬器，僅供娛樂",
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                color = Color(0x99FFFFFF),
                fontSize = 11.sp
            )
        }
    }
}
