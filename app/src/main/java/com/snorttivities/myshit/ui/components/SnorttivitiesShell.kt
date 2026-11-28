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
    currentRoute: String,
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
                    onNavigate = { route -> menuExpanded = false; onNavigate(route) }
                )
            }
        },
        bottomBar = {
            if (!isFullscreen) SnorttivitiesBottomNavigation(currentRoute, onNavigate)
        },
        content = { innerPadding -> content(if (isFullscreen) PaddingValues(0.dp) else innerPadding) }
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
        "home" to "Home", "music" to "Music & 200% Amp", "video" to "Video Player",
        "watch_together" to "Watch Together", "streamer" to "Streamer", "studio" to "Multitrack Studio",
        "downloads" to "Downloads", "settings" to "Settings"
    )
    Column(Modifier.fillMaxWidth().background(LeatherDark).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                IconButton(onClick = onMenuToggle) { Icon(Icons.Default.Menu, "Menu", tint = AntiqueGold) }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = onMenuDismiss, modifier = Modifier.background(LeatherCard).border(1.dp, GoldBorderBrush, RoundedCornerShape(8.dp))) {
                    menuItems.forEach { (route, label) -> DropdownMenuItem(text = { Text(label, color = CreamText) }, onClick = { onNavigate(route) }) }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigate("home") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(LeatherCard).border(1.dp, GoldBorderBrush, CircleShape), contentAlignment = Alignment.Center) {
                        Text("T J", color = BrightGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(7.dp))
                    Text("MY SHIT", color = BrightGold, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                }
                Text("— SNORTTIVITIES —", color = MutedGoldText, fontSize = 9.sp, letterSpacing = 2.sp)
            }
            IconButton(onClick = { onNavigate("settings") }) { Icon(Icons.Default.Settings, "Settings", tint = AntiqueGold) }
        }
        HorizontalDivider(thickness = 1.dp, color = BurnishedGold)
    }
}

@Composable
private fun SnorttivitiesBottomNavigation(currentRoute: String, onNavigate: (String) -> Unit) {
    val tabs = listOf(
        Triple("home", "Home", Icons.Default.Home),
        Triple("music", "Music", Icons.Default.MusicNote),
        Triple("video", "Video", Icons.Default.Movie),
        Triple("downloads", "Downloads", Icons.Default.Download),
        Triple("studio", "Studio", Icons.Default.GraphicEq)
    )
    Row(
        Modifier.fillMaxWidth().background(LeatherDark).navigationBarsPadding()
            .border(1.dp, GoldBorderBrush, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onNavigate(route) }.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = label, tint = if (selected) NeonPurple else AntiqueGold, modifier = Modifier.size(23.dp))
                Text(label, color = if (selected) NeonPurple else BrightGold, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
