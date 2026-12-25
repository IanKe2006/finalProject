package com.example.gachasim.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gachasim.data.BannerData
import com.example.gachasim.data.Item
import com.example.gachasim.data.Rarity

private val LockedBrush = Brush.verticalGradient(listOf(Color(0xFF2B2F42), Color(0xFF1A1C28)))

@Composable
fun CodexScreen(vm: GachaViewModel, onBack: () -> Unit) {
    val items = BannerData.allItems
    val ownedCount = items.count { (vm.collection[it.name] ?: 0) > 0 }
    var detail by remember { mutableStateOf<Item?>(null) }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("圖鑑", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(16.dp))
            Text("已收集 $ownedCount / ${items.size}", color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            Button(onClick = onBack) { Text("返回") }
        }
        LinearProgressIndicator(
            progress = { if (items.isEmpty()) 0f else ownedCount / items.size.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(112.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(Rarity.FIVE, Rarity.FOUR, Rarity.THREE).forEach { rarity ->
                val group = items.filter { it.rarity == rarity }
                if (group.isNotEmpty()) {
                    val got = group.count { (vm.collection[it.name] ?: 0) > 0 }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            "★".repeat(rarity.stars) + "   $got / ${group.size}",
                            color = rarity.color(),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(group, key = { it.name }) { item ->
                        CodexCard(item, vm.collection[item.name] ?: 0) { detail = item }
                    }
                }
            }
        }
    }

    detail?.let { item ->
        val count = vm.collection[item.name] ?: 0
        AlertDialog(
            onDismissRequest = { detail = null },
            confirmButton = { TextButton(onClick = { detail = null }) { Text("關閉") } },
            title = { Text(item.name) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(120.dp).clip(RoundedCornerShape(12.dp)).background(item.rarity.brush()).padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val res = ItemImages.of(item)
                        if (res != null) {
                            Image(painterResource(res), item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        } else {
                            Text(item.type.label, color = Color.White)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("★".repeat(item.rarity.stars), color = item.rarity.color(), fontSize = 20.sp)
                        Text(item.type.label)
                        Text("已獲得 ×$count")
                    }
                }
            }
        )
    }
}

@Composable
private fun CodexCard(item: Item, count: Int, onClick: () -> Unit) {
    val unlocked = count > 0
    Column(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (unlocked) item.rarity.brush() else LockedBrush)
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (unlocked) "×$count" else " ",
            color = Color.White,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.End)
        )
        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
            val res = ItemImages.of(item)
            if (res != null) {
                Image(
                    painter = painterResource(res),
                    contentDescription = if (unlocked) item.name else "未解鎖",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                    // 未解鎖：只顯示深色剪影
                    colorFilter = if (unlocked) null else ColorFilter.tint(Color(0xFF0A0B12), BlendMode.SrcIn)
                )
            } else {
                Text(
                    if (unlocked) item.type.label else "？",
                    color = Color(0xCCFFFFFF),
                    fontSize = 22.sp
                )
            }
        }
        Text(
            if (unlocked) item.name else "？？？",
            color = if (unlocked) Color.White else Color(0xFF8A8FA8),
            fontSize = 12.sp,
            lineHeight = 14.sp,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}
