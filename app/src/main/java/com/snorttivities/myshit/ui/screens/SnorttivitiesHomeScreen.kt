package com.snorttivities.myshit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snorttivities.myshit.data.AudioTrack
import com.snorttivities.myshit.ui.theme.*
import com.snorttivities.myshit.viewmodel.MyShitUiState

@Composable
fun SnorttivitiesHomeScreen(
    uiState: MyShitUiState,
    onSearchChange: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onPlayTrack: (AudioTrack) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Obsidian),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { DashboardHero() }
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search your library", color = MutedGoldText) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonPurple) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = BurnishedGold,
                    focusedTextColor = CreamText,
                    unfocusedTextColor = CreamText,
                    focusedContainerColor = LeatherCard,
                    unfocusedContainerColor = LeatherCard
                )
            )
        }
        item {
            FeaturedPlayer(
                uiState = uiState,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious
            )
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DashboardTile("My Music", Icons.Default.MusicNote, Modifier.weight(1f)) { onNavigate("music") }
                DashboardTile("Videos", Icons.Default.Movie, Modifier.weight(1f)) { onNavigate("video") }
                DashboardTile("Downloads", Icons.Default.Download, Modifier.weight(1f)) { onNavigate("downloads") }
                DashboardTile("Studio", Icons.Default.GraphicEq, Modifier.weight(1f)) { onNavigate("studio") }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("⚜", color = AntiqueGold, fontSize = 23.sp)
                    Text("Recently Played", color = BrightGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { onNavigate("music") }) {
                    Text("See All  ›", color = NeonPurple, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (uiState.recentlyPlayed.isEmpty()) {
            item {
                Text(
                    "Scan your music library to see your recent favorites here.",
                    color = MutedGoldText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        } else {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.recentlyPlayed) { track -> RecentTrackCard(track, onClick = { onPlayTrack(track) }) }
                }
            }
        }
    }
}

@Composable
private fun DashboardHero() {
    Box(
        modifier = Modifier.fillMaxWidth().height(188.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF09030F), Color(0xFF32105A), Color(0xFF09030F))))
            .border(1.dp, GoldBorderBrush)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(Modifier.align(Alignment.CenterStart).width(160.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("☃", fontSize = 64.sp, lineHeight = 68.sp)
            Text("YOUR MEDIA.", color = CreamText, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("YOUR WAY.", color = NeonPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Column(Modifier.align(Alignment.CenterEnd), horizontalAlignment = Alignment.End) {
            Box(
                Modifier.size(58.dp).clip(RoundedCornerShape(50)).background(LeatherDark)
                    .border(2.dp, GoldBorderBrush, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                // Keep TJ as the signature mark; the connected letters form the pi-like monogram.
                Text("T J", color = BrightGold, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(6.dp))
            Text("MY SHIT", color = BrightGold, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            Text("SNORTTIVITIES", color = NeonPurple, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            Spacer(Modifier.height(7.dp))
            Text("MUSIC • VIDEO • MORE", color = CreamText, fontSize = 9.sp, letterSpacing = 1.2.sp)
        }
        Text("⚜", Modifier.align(Alignment.BottomCenter), color = AntiqueGold, fontSize = 22.sp)
    }
}

@Composable
private fun FeaturedPlayer(
    uiState: MyShitUiState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF17101D), Color(0xFF08060B))))
            .border(2.dp, GoldBorderBrush, RoundedCornerShape(24.dp)).padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(102.dp).clip(RoundedCornerShape(18.dp))
                    .background(Brush.radialGradient(listOf(NeonPurple, LeatherDark, Obsidian)))
                    .border(1.dp, AntiqueGold, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚜", fontSize = 35.sp, color = BrightGold)
                    Text("SNORTTIVITIES", fontSize = 8.sp, color = BrightGold, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("${uiState.currentTitle}", color = BrightGold, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("SNORTTIVITIES", color = NeonPurple, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(uiState.currentArtist, color = CreamText, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                    listOf(10, 18, 12, 27, 21, 33, 17, 26, 12, 20, 9).forEachIndexed { index, height ->
                        Box(Modifier.width(5.dp).height((height * 0.7f).dp).clip(RoundedCornerShape(3.dp)).background(if (index % 2 == 0) NeonPurple else RoyalPurple))
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF38333B))) {
            Box(Modifier.fillMaxWidth(uiState.progressFraction.coerceIn(0f, 1f)).fillMaxHeight().background(PurpleGlowBrush))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("NOW PLAYING", color = MutedGoldText, fontSize = 10.sp)
            Text("200% AMP READY", color = NeonPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious) { Icon(Icons.Default.SkipPrevious, "Previous", tint = BrightGold, modifier = Modifier.size(32.dp)) }
            Box(Modifier.padding(horizontal = 8.dp).size(58.dp).clip(RoundedCornerShape(50)).background(LeatherDark).border(2.dp, NeonPurple, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                IconButton(onClick = onPlayPause) {
                    Icon(if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause", tint = BrightGold, modifier = Modifier.size(34.dp))
                }
            }
            IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, "Next", tint = BrightGold, modifier = Modifier.size(32.dp)) }
        }
    }
}

@Composable
private fun DashboardTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(94.dp).clip(RoundedCornerShape(17.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF31104B), Color(0xFF100A17))))
            .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = title, tint = BrightGold, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(5.dp))
        Text(title, color = CreamText, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun RecentTrackCard(track: AudioTrack, onClick: () -> Unit) {
    Column(Modifier.width(138.dp).clickable(onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.radialGradient(listOf(RoyalPurple, LeatherDark, Obsidian)))
                .border(1.dp, AntiqueGold, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(52.dp))
            Text("⚜", Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp), color = BrightGold, fontSize = 18.sp)
        }
        Text(track.title, color = CreamText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
        Text(track.artist, color = MutedGoldText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
