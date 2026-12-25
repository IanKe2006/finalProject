package com.example.gachasim.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.gachasim.data.Rarity

private val GachaColors = darkColorScheme(
    primary = Color(0xFFFFC857),
    onPrimary = Color(0xFF2B2000),
    background = Color(0xFF14161F),
    surface = Color(0xFF1E2130),
    onBackground = Color(0xFFECECF1),
    onSurface = Color(0xFFECECF1)
)

@Composable
fun GachaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GachaColors, content = content)
}

/** 星級代表色 */
fun Rarity.color(): Color = when (this) {
    Rarity.FIVE -> Color(0xFFFFB13B)
    Rarity.FOUR -> Color(0xFFB47BFF)
    Rarity.THREE -> Color(0xFF6FA8DC)
}

/** 星級背景漸層（取代角色圖片） */
fun Rarity.brush(): Brush = when (this) {
    Rarity.FIVE -> Brush.verticalGradient(listOf(Color(0xFFFFD98A), Color(0xFFB8741F)))
    Rarity.FOUR -> Brush.verticalGradient(listOf(Color(0xFFC9A0FF), Color(0xFF5B3A99)))
    Rarity.THREE -> Brush.verticalGradient(listOf(Color(0xFF8DB8E6), Color(0xFF2F5A8A)))
}
