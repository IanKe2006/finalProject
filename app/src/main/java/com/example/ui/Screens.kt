package com.example.gachasim.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gachasim.data.BannerData
import com.example.gachasim.data.BannerState
import com.example.gachasim.data.GachaEngine
import com.example.gachasim.data.PullRecord
import com.example.gachasim.data.Rarity
import kotlinx.coroutines.delay

private val BgBrush = Brush.verticalGradient(listOf(Color(0xFF263050), Color(0xFF12141C)))

private enum class Screen { TITLE, WISH, HISTORY, CODEX }

@Composable
fun GachaApp(vm: GachaViewModel = viewModel()) {
    var screen by remember { mutableStateOf(Screen.TITLE) }
    var codexOrigin by remember { mutableStateOf(Screen.WISH) }
    val ownedCount = BannerData.allItems.count { (vm.collection[it.name] ?: 0) > 0 }

    fun openCodex() {
        codexOrigin = screen
        screen = Screen.CODEX
    }

    // 返回鍵：結果畫面 → 關閉；其他畫面 → 回上一層
    BackHandler(enabled = vm.lastResults.isEmpty() && screen != Screen.TITLE) {
        screen = when (screen) {
            Screen.WISH -> Screen.TITLE
            Screen.CODEX -> codexOrigin
            else -> Screen.WISH
        }
    }
    BackHandler(enabled = vm.lastResults.isNotEmpty()) { vm.dismissResults() }

    Box(Modifier.fillMaxSize().background(BgBrush)) {
        if (screen == Screen.TITLE) {
            TitleScreen(
                collectedText = "$ownedCount/${BannerData.allItems.size}",
                onEnter = { screen = Screen.WISH },
                onOpenCodex = { openCodex() }
            )
        } else {
            Box(Modifier.fillMaxSize().displayCutoutPadding()) {
                when (screen) {
                    Screen.WISH -> WishScreen(
                        vm,
                        onBack = { screen = Screen.TITLE },
                        onOpenHistory = { screen = Screen.HISTORY },
                        onOpenCodex = { openCodex() }
                    )
                    Screen.HISTORY -> HistoryScreen(vm, onBack = { screen = Screen.WISH })
                    Screen.CODEX -> CodexScreen(vm, onBack = { screen = codexOrigin })
                    else -> Unit
                }
            }
        }
        if (vm.lastResults.isNotEmpty()) {
            ResultOverlay(vm.lastResults, onDismiss = vm::dismissResults)
        }
    }
}

// ───────────────────────── 祈願主畫面（橫向） ─────────────────────────

@Composable
fun WishScreen(
    vm: GachaViewModel,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCodex: () -> Unit
) {
    val banner = BannerData.all[vm.selectedBanner]
    val state = vm.states.getValue(banner.id)
    val totalSpent = vm.states.values.sumOf { it.totalPulls } * GachaEngine.PRIMOGEMS_PER_PULL

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ── 上方：返回主畫面 + 祈願池切換列 ──
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 14.dp)) {
                Text("‹ 主畫面")
            }
            Spacer(Modifier.width(10.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BannerData.all.forEachIndexed { i, b ->
                    BannerChip(b.name, selected = i == vm.selectedBanner) { vm.selectBanner(i) }
                }
            }
            Text("已花費原石 $totalSpent", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(12.dp))
            OutlinedButton(onClick = onOpenCodex, contentPadding = PaddingValues(horizontal = 16.dp)) {
                Text("圖鑑")
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onOpenHistory, contentPadding = PaddingValues(horizontal = 16.dp)) {
                Text("紀錄")
            }
        }

        // ── 中間：祈願池展示區 ──
        Row(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            FeaturedPanel(
                title = banner.featuredFive?.name ?: banner.name,
                subtitle = if (banner.featuredFive != null) "限定五星 UP" else "五星從常駐池抽出",
                imageRes = banner.featuredFive?.let { ItemImages.of(it) },
                modifier = Modifier.weight(1.4f).fillMaxHeight()
            )
            Column(
                Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(banner.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(banner.description, style = MaterialTheme.typography.bodyMedium)
                if (banner.featuredFours.isNotEmpty()) {
                    Text("四星 UP", color = Rarity.FOUR.color(), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        banner.featuredFours.forEach { MiniCard(it.name, Rarity.FOUR, Modifier.weight(1f)) }
                    }
                }
            }
        }

        // ── 下方：保底資訊 + 祈願按鈕 ──
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PityBar("五星保底", state.pity5, GachaEngine.HARD_PITY_5, Rarity.FIVE)
                PityBar("四星保底", state.pity4, GachaEngine.HARD_PITY_4, Rarity.FOUR)
                val rate = "%.1f".format(GachaEngine.fiveStarRate(state.pity5) * 100)
                val status = if (banner.isEvent) {
                    (if (state.guaranteed5) "大保底" else "小保底") + " · "
                } else ""
                Text(
                    "${status}下一抽五星 $rate% · 累計 ${state.totalPulls} 抽",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            PullButton("祈願 ×1", GachaEngine.PRIMOGEMS_PER_PULL) { vm.pull(1) }
            PullButton("祈願 ×10", GachaEngine.PRIMOGEMS_PER_PULL * 10) { vm.pull(10) }
        }
    }
}

@Composable
private fun BannerChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color(0x33FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/** 取代角色立繪：用五星背景色的大面板 */
@Composable
private fun FeaturedPanel(title: String, subtitle: String, imageRes: Int?, modifier: Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Rarity.FIVE.brush())
            .border(2.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
            )
        }
        Text(
            subtitle,
            modifier = Modifier.align(Alignment.TopStart),
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Column(Modifier.align(Alignment.BottomStart)) {
            Text("★★★★★", color = Color.White, fontSize = 18.sp)
            Text(title, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MiniCard(name: String, rarity: Rarity, modifier: Modifier) {
    Box(
        modifier
            .height(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(rarity.brush())
            .padding(6.dp)
    ) {
        Text(
            name,
            modifier = Modifier.align(Alignment.BottomStart),
            color = Color.White,
            fontSize = 11.sp,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun PityBar(label: String, value: Int, max: Int, rarity: Rarity) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = rarity.color(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text("$value / $max", style = MaterialTheme.typography.bodySmall)
        }
        LinearProgressIndicator(
            progress = { value / max.toFloat() },
            modifier = Modifier.fillMaxWidth(),
            color = rarity.color()
        )
    }
}

@Composable
private fun PullButton(label: String, cost: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(150.dp).height(56.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontWeight = FontWeight.Bold)
            Text("$cost 原石", fontSize = 11.sp)
        }
    }
}

// ───────────────────────── 抽卡結果（全螢幕，橫向卡片列） ─────────────────────────

@Composable
fun SummaryScreen(results: List<PullRecord>, onDismiss: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xF2101420))
            .pointerInput(Unit) { detectTapGestures { } } // 擋住底下的點擊
    ) {
        Column(
            Modifier.fillMaxSize().displayCutoutPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("祈願結果", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                results.forEachIndexed { i, r ->
                    val m = if (results.size == 1) Modifier.width(150.dp) else Modifier.weight(1f)
                    ResultCard(r, i, m.fillMaxHeight())
                }
            }
            Button(onClick = onDismiss, modifier = Modifier.width(160.dp)) { Text("確定") }
        }
    }
}

@Composable
private fun ResultCard(r: PullRecord, index: Int, modifier: Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 110L)
        visible = true
    }
    val progress by animateFloatAsState(if (visible) 1f else 0f, tween(350), label = "reveal")
    val shape = RoundedCornerShape(12.dp)
    val isFive = r.item.rarity == Rarity.FIVE

    Column(
        modifier
            .graphicsLayer {
                alpha = progress
                scaleX = 0.8f + 0.2f * progress
                scaleY = 0.8f + 0.2f * progress
            }
            .clip(shape)
            .background(r.item.rarity.brush())
            .then(if (isFive) Modifier.border(2.dp, Color(0xFFFFF1B8), shape) else Modifier)
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            listOfNotNull(if (r.isNew) "NEW" else null, if (r.isFeatured) "UP" else null).joinToString(" "),
            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold
        )
        Box(
            Modifier.weight(1f).fillMaxWidth().padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val res = ItemImages.of(r.item)
            if (res != null) {
                Image(
                    painter = painterResource(res),
                    contentDescription = r.item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(r.item.type.label, color = Color(0xCCFFFFFF), fontSize = 11.sp)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("★".repeat(r.item.rarity.stars), color = Color.White, fontSize = 12.sp)
            Text(
                r.item.name,
                color = Color.White,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ───────────────────────── 紀錄畫面（橫向） ─────────────────────────

@Composable
fun HistoryScreen(vm: GachaViewModel, onBack: () -> Unit) {
    val history = vm.history
    val fives = history.filter { it.item.rarity == Rarity.FIVE }
    val fours = history.count { it.item.rarity == Rarity.FOUR }
    val threes = history.count { it.item.rarity == Rarity.THREE }
    val avg = if (fives.isEmpty()) null else fives.map { it.pityCount }.average()
    var confirmReset by remember { mutableStateOf(false) }

    Row(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(Modifier.weight(0.8f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("抽卡紀錄", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("統計（最近 ${history.size} 筆）", fontWeight = FontWeight.Bold)
                    Text("★5：${fives.size}", color = Rarity.FIVE.color())
                    Text("★4：$fours", color = Rarity.FOUR.color())
                    Text("★3：$threes", color = Rarity.THREE.color())
                    Text(
                        if (avg != null) "平均 ${"%.1f".format(avg)} 抽出一個五星" else "尚未抽到五星",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
                Text("清除全部紀錄與保底")
            }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("返回祈願") }
        }

        if (history.isEmpty()) {
            Box(Modifier.weight(1.6f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Text("還沒有紀錄，去祈願看看吧！")
            }
        } else {
            LazyColumn(
                Modifier.weight(1.6f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(history.asReversed()) { RecordRow(it) }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("確定要清除？") },
            text = { Text("所有祈願池的保底進度、抽卡紀錄與圖鑑都會被刪除，無法復原。") },
            confirmButton = {
                TextButton(onClick = { vm.resetAll(); confirmReset = false }) { Text("清除") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun RecordRow(r: PullRecord) {
    val c = r.item.rarity.color()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(r.item.rarity.brush())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val res = ItemImages.of(r.item)
        if (res != null) {
            Image(
                painter = painterResource(res),
                contentDescription = r.item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text("★".repeat(r.item.rarity.stars), color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                r.item.name + if (r.isFeatured) "  [UP]" else "",
                color = Color.White,
                fontWeight = if (r.item.rarity == Rarity.FIVE) FontWeight.Bold else FontWeight.Normal
            )
            val sub = buildList {
                add(r.item.type.label)
                if (r.pityCount > 0) add("第 ${r.pityCount} 抽出貨")
                add(BannerData.nameOf(r.bannerId))
            }.joinToString(" · ")
            Text(sub, color = Color(0xCCFFFFFF), style = MaterialTheme.typography.bodySmall)
        }
    }
}
