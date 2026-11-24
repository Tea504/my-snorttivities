package com.snorttivities.myshit.ui.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snorttivities.myshit.ui.theme.*
import com.snorttivities.myshit.viewmodel.MyShitUiState

@Composable
fun SnorttivitiesShell(
    uiState: MyShitUiState,
    isFullscreen: Boolean,
    onNavigate: (String) -> Unit,
    onExpandNowPlaying: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Obsidian,
        topBar = {
            if (!isFullscreen) {
                SnorttivitiesTopBanner(
                    menuExpanded = menuExpanded,
                    onMenuToggle = { menuExpanded = !menuExpanded },
                    onMenuDismiss = { menuExpanded = false },
                    onNavigate = { route ->
                        menuExpanded = false
                        onNavigate(route)
                    }
                )
            }
        },
        bottomBar = {
            if (!isFullscreen) {
                StationaryNowPlayingBar(
                    uiState = uiState,
                    onAmpClick = { onNavigate("music") },
                    onExpandNowPlaying = onExpandNowPlaying,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious
                )
            }
        },
        content = { innerPadding ->
            content(if (isFullscreen) PaddingValues(0.dp) else innerPadding)
        }
    )
}

@Composable
private fun SnorttivitiesTopBanner(
    menuExpanded: Boolean,
    onMenuToggle: () -> Unit,
    onMenuDismiss: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val menuItems = listOf(
        "home" to "Home",
        "music" to "Music & 200% Amp",
        "video" to "Video Player",
        "watch_together" to "Watch Together",
        "streamer" to "Streamer",
        "studio" to "Multitrack Studio",
        "downloads" to "Downloads",
        "settings" to "Settings"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LeatherDark)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                IconButton(onClick = onMenuToggle) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = AntiqueGold)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = onMenuDismiss,
                    modifier = Modifier
                        .background(LeatherCard)
                        .border(1.dp, GoldBorderBrush, RoundedCornerShape(8.dp))
                ) {
                    menuItems.forEach { (route, label) ->
                        DropdownMenuItem(
                            text = { Text(label, color = CreamText) },
                            onClick = { onNavigate(route) }
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onNavigate("home") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(LeatherCard)
                            .border(1.dp, GoldBorderBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("TJ", color = BrightGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "MY SHIT",
                        color = BrightGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                }
                Text(
                    text = "— SNORTTIVITIES —",
                    color = MutedGoldText,
                    fontSize = 10.sp,
                    letterSpacing = 2.5.sp
                )
            }

            IconButton(onClick = { onNavigate("settings") }) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = AntiqueGold)
            }
        }

        HorizontalDivider(thickness = 1.dp, color = BurnishedGold)
    }
}

@Composable
private fun StationaryNowPlayingBar(
    uiState: MyShitUiState,
    onAmpClick: () -> Unit,
    onExpandNowPlaying: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LeatherDark)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(LeatherCard)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(uiState.progressFraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(PurpleGlowBrush)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onExpandNowPlaying)
            ) {
                Text(
                    text = uiState.currentTitle,
                    color = CreamText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = uiState.currentArtist,
                    color = MutedGoldText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (uiState.ampEnabled && uiState.boostPercent > 100) {
                val badgeColor = if (uiState.boostPercent > 150) OverdriveMagenta else RoyalPurple
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeColor.copy(alpha = 0.25f))
                        .border(1.dp, badgeColor, RoundedCornerShape(12.dp))
                        .clickable { onAmpClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "AMP ${uiState.boostPercent}%",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(onClick = onExpandNowPlaying) {
                Icon(Icons.Default.Fullscreen, contentDescription = "Open now playing", tint = AntiqueGold)
            }
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = AntiqueGold)
            }
            IconButton(onClick = onPlayPause) {
                Icon(
                    imageVector = if (uiState.isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                    contentDescription = "Play/Pause",
                    tint = BrightGold,
                    modifier = Modifier.size(34.dp)
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = AntiqueGold)
            }
        }
    }
}
