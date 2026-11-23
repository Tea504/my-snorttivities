package com.snorttivities.myshit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Obsidian = Color(0xFF07050A)
val LeatherDark = Color(0xFF120D18)
val LeatherCard = Color(0xFF1A1224)
val AntiqueGold = Color(0xFFD4AF37)
val BurnishedGold = Color(0xFF8C6B1F)
val BrightGold = Color(0xFFF3D578)
val RoyalPurple = Color(0xFF8A2BE2)
val NeonPurple = Color(0xFFB54CFF)
val OverdriveMagenta = Color(0xFFFF2E93)
val CreamText = Color(0xFFF5EEDB)
val MutedGoldText = Color(0xFFB8A67D)

val GoldBorderBrush = Brush.linearGradient(
    colors = listOf(BurnishedGold, AntiqueGold, BrightGold, BurnishedGold)
)

val PurpleGlowBrush = Brush.horizontalGradient(
    colors = listOf(RoyalPurple, NeonPurple)
)

private val SnorttivitiesColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = Obsidian,
    secondary = RoyalPurple,
    onSecondary = CreamText,
    tertiary = OverdriveMagenta,
    background = Obsidian,
    onBackground = CreamText,
    surface = LeatherDark,
    onSurface = CreamText,
    surfaceVariant = LeatherCard,
    onSurfaceVariant = MutedGoldText,
    outline = BurnishedGold
)

@Composable
fun SnorttivitiesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SnorttivitiesColorScheme,
        content = content
    )
}
