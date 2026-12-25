package com.example.gachasim.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gachasim.data.PullRecord
import com.example.gachasim.data.Rarity
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 祈願結果流程：
 *   流星動畫 → 逐張全螢幕揭曉（點擊下一張，可跳過）→ 十連總覽
 * 單抽時，看完那一張就直接關閉。
 */
@Composable
fun ResultOverlay(results: List<PullRecord>, onDismiss: () -> Unit) {
    val total = results.size
    var intro by remember { mutableStateOf(true) }
    var index by remember { mutableIntStateOf(0) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures { } } // 擋住底下的點擊
    ) {
        when {
            intro -> MeteorIntro(
                topStars = results.maxOf { it.item.rarity.stars },
                onFinished = { intro = false }
            )

            index < total -> key(index) {
                RevealScreen(
                    r = results[index],
                    index = index,
                    total = total,
                    onNext = {
                        if (index + 1 < total) index += 1
                        else if (total == 1) onDismiss()
                        else index = total
                    },
                    onSkip = { if (total == 1) onDismiss() else index = total }
                )
            }

            else -> SummaryScreen(results, onDismiss)
        }
    }
}

// ───────────────────────── 流星動畫 ─────────────────────────

@Composable
private fun MeteorIntro(topStars: Int, onFinished: () -> Unit) {
    val color = when (topStars) {
        5 -> Rarity.FIVE.color()
        4 -> Rarity.FOUR.color()
        else -> Rarity.THREE.color()
    }
    val p = remember { Animatable(0f) }
    val stars = remember {
        val rnd = Random(7)
        List(70) { Triple(rnd.nextFloat(), rnd.nextFloat(), 0.5f + rnd.nextFloat() * 1.8f) }
    }
    LaunchedEffect(Unit) {
        p.animateTo(1f, tween(1500, easing = LinearEasing))
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { onFinished() } } // 點一下可跳過動畫
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF05070F), Color(0xFF1B2447))))
            stars.forEach { (x, y, r) ->
                drawCircle(Color.White.copy(alpha = 0.7f), r.dp.toPx(), Offset(x * size.width, y * size.height))
            }
            val t = p.value
            val start = Offset(size.width * 0.1f, -size.height * 0.15f)
            val end = Offset(size.width * 0.9f, size.height * 1.1f)
            val head = lerp(start, end, t)
            val tail = lerp(start, end, (t - 0.4f).coerceAtLeast(0f))
            drawLine(color.copy(alpha = 0.22f), tail, head, 40.dp.toPx(), StrokeCap.Round)
            drawLine(color.copy(alpha = 0.5f), tail, head, 18.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White, tail, head, 6.dp.toPx(), StrokeCap.Round)
            drawCircle(color.copy(alpha = 0.5f), 26.dp.toPx(), head)
            drawCircle(Color.White, 10.dp.toPx(), head)
            if (t > 0.8f) {
                drawRect(color.copy(alpha = ((t - 0.8f) / 0.2f).coerceIn(0f, 1f) * 0.85f))
            }
        }
    }
}

// ───────────────────────── 單張全螢幕揭曉 ─────────────────────────

private fun Rarity.deep(): Color = when (this) {
    Rarity.FIVE -> Color(0xFF3A2208)
    Rarity.FOUR -> Color(0xFF22123F)
    Rarity.THREE -> Color(0xFF0F2036)
}

@Composable
private fun RevealScreen(
    r: PullRecord,
    index: Int,
    total: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val rarity = r.item.rarity
    val c = rarity.color()
    val appear = remember { Animatable(0f) }
    var starsShown by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { appear.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) {
        delay(400)
        repeat(rarity.stars) {
            delay(170)
            starsShown = it + 1
        }
    }
    val pulse = rememberInfiniteTransition(label = "pulse")
    val hintAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "hint"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(c.copy(alpha = 0.55f), rarity.deep())))
            .pointerInput(Unit) { detectTapGestures { onNext() } }
    ) {
        if (rarity != Rarity.THREE) Rays(c, strong = rarity == Rarity.FIVE)

        Box(Modifier.fillMaxSize().displayCutoutPadding()) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 40.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 左：圖片（淡入 + 由下往上浮現 + 放大）
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val a = appear.value
                            alpha = a
                            val s = 0.6f + 0.4f * a
                            scaleX = s
                            scaleY = s
                            translationY = (1f - a) * 60.dp.toPx()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val res = ItemImages.of(r.item)
                    if (res != null) {
                        Image(
                            painter = painterResource(res),
                            contentDescription = r.item.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxHeight(0.92f).fillMaxWidth()
                        )
                    } else {
                        // 沒有圖片：用星級背景色的大卡片代替
                        Box(
                            Modifier
                                .fillMaxHeight(0.8f)
                                .aspectRatio(0.62f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(rarity.brush())
                                .border(2.dp, Color(0x88FFFFFF), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(r.item.type.label, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 右：星星逐顆亮起 + 名稱
                Column(
                    Modifier.weight(1f).graphicsLayer { alpha = appear.value },
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row {
                        repeat(rarity.stars) { i -> StarGlyph(shown = i < starsShown, color = c) }
                    }
                    Text(r.item.name, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(
                        r.item.type.label + if (r.isFeatured) " · UP" else "",
                        color = c,
                        fontSize = 16.sp
                    )
                    if (r.isNew) {
                        Text(
                            "NEW",
                            color = Color(0xFF2B2000),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFC857))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (r.pityCount > 0 && rarity != Rarity.THREE) {
                        Text("第 ${r.pityCount} 抽出貨", color = Color(0xCCFFFFFF), fontSize = 14.sp)
                    }
                }
            }

            Text(
                "${index + 1} / $total",
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                color = Color(0xCCFFFFFF)
            )
            if (total > 1) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                ) { Text("跳過 ▶▶", color = Color.White) }
            }
            Text(
                "點擊任意處繼續",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .graphicsLayer { alpha = hintAlpha },
                color = Color.White,
                fontSize = 13.sp
            )
        }

        // 四星 / 五星出場閃光
        if (rarity != Rarity.THREE) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (1f - appear.value * 1.6f).coerceAtLeast(0f) * 0.85f }
                    .background(c)
            )
        }
    }
}

@Composable
private fun StarGlyph(shown: Boolean, color: Color) {
    val s by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "star"
    )
    Text(
        "★",
        color = color,
        fontSize = 38.sp,
        modifier = Modifier.graphicsLayer {
            alpha = s
            val k = 0.3f + 0.7f * s
            scaleX = k
            scaleY = k
        }
    )
}

/** 緩慢旋轉的放射光芒 */
@Composable
private fun Rays(color: Color, strong: Boolean) {
    val t = rememberInfiniteTransition(label = "rays")
    val angle by t.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "angle"
    )
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.27f, size.height * 0.5f)
        val radius = maxOf(size.width, size.height) * 1.2f
        val n = 12
        rotate(angle, center) {
            for (i in 0 until n) {
                val a0 = Math.toRadians(i * 360.0 / n)
                val a1 = Math.toRadians(i * 360.0 / n + 360.0 / n / 2)
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + (radius * cos(a0)).toFloat(), center.y + (radius * sin(a0)).toFloat())
                    lineTo(center.x + (radius * cos(a1)).toFloat(), center.y + (radius * sin(a1)).toFloat())
                    close()
                }
                drawPath(path, color.copy(alpha = if (strong) 0.14f else 0.09f))
            }
        }
    }
}
