package com.snorttivities.myshit.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snorttivities.myshit.data.AudioTrack
import com.snorttivities.myshit.ui.theme.*
import com.snorttivities.myshit.viewmodel.MyShitUiState

@Composable
fun HomeScreen(
    uiState: MyShitUiState,
    onSearchChange: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onPlayTrack: (AudioTrack) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search your library...", color = MutedGoldText) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AntiqueGold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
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
            Text(
                text = "QUICK ACCESS",
                color = AntiqueGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("Music", Icons.Default.MusicNote, Modifier.weight(1f)) { onNavigate("music") }
                    QuickTile("Video", Icons.Default.Movie, Modifier.weight(1f)) { onNavigate("video") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("Downloads", Icons.Default.Download, Modifier.weight(1f)) { onNavigate("downloads") }
                    QuickTile("Studio", Icons.Default.GraphicEq, Modifier.weight(1f)) { onNavigate("studio") }
                }
            }
        }

        item {
            Text(
                text = "RECENTLY PLAYED",
                color = AntiqueGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        if (uiState.recentlyPlayed.isEmpty()) {
            item {
                SnorttivitiesCard {
                    Text(
                        text = "No tracks played yet. Open Music to scan your phone's audio library and fire up the 200% Amplifier.",
                        color = MutedGoldText,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(uiState.recentlyPlayed) { track ->
                TrackRow(track = track, onClick = { onPlayTrack(track) })
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(LeatherCard)
            .border(1.dp, GoldBorderBrush, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = title, tint = BrightGold, modifier = Modifier.size(28.dp))
            Text(title, color = CreamText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
fun MusicScreen(
    uiState: MyShitUiState,
    onScanAudio: () -> Unit,
    onPlayTrack: (AudioTrack) -> Unit,
    onBoostChange: (Int) -> Unit,
    onClipGuardToggle: (Boolean) -> Unit,
    onEqPresetSelect: (String) -> Unit
) {
    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onScanAudio()
    }

    val boostColor = when {
        uiState.boostPercent > 150 -> OverdriveMagenta
        uiState.boostPercent > 100 -> NeonPurple
        else -> AntiqueGold
    }

    val eqPresets = listOf("Flat", "NOLA Bounce", "Velvet Lounge", "Bass Boost")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            SnorttivitiesCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("200% AUDIO AMPLIFIER", color = BrightGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${uiState.boostPercent}%", color = boostColor, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }

                Slider(
                    value = uiState.boostPercent.toFloat(),
                    onValueChange = { onBoostChange(it.toInt()) },
                    valueRange = 0f..uiState.maxCapPercent.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = boostColor,
                        activeTrackColor = boostColor,
                        inactiveTrackColor = LeatherDark
                    )
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf(100 to "100%", 125 to "125%", 150 to "150%", 200 to "MAX").forEach { (pct, label) ->
                        TextButton(onClick = { onBoostChange(pct) }, enabled = pct <= uiState.maxCapPercent) {
                            Text(
                                text = label,
                                color = if (uiState.boostPercent == pct) BrightGold else MutedGoldText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Clip Guard Limiter", color = CreamText, fontSize = 13.sp)
                    Switch(
                        checked = uiState.clipGuardEnabled,
                        onCheckedChange = onClipGuardToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = BrightGold, checkedTrackColor = RoyalPurple)
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text("5-BAND EQ PRESET", color = MutedGoldText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    eqPresets.forEach { preset ->
                        FilterChip(
                            selected = uiState.eqPreset == preset,
                            onClick = { onEqPresetSelect(preset) },
                            label = { Text(preset, fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("LOCAL LIBRARY (${uiState.tracks.size})", color = AntiqueGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { permissionLauncher.launch(audioPermission) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Scan Audio", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        if (uiState.tracks.isEmpty()) {
            item {
                SnorttivitiesCard {
                    Text(
                        text = "Tap 'Scan Audio' above to grant storage permission and load your phone's MP3, FLAC, OGG, WAV, and AAC tracks.",
                        color = MutedGoldText,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(uiState.tracks) { track ->
                TrackRow(track = track, onClick = { onPlayTrack(track) })
            }
        }
    }
}

@Composable
fun NowPlayingScreen(
    uiState: MyShitUiState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AntiqueGold)
            }
            Text(
                text = "NOW PLAYING",
                color = AntiqueGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(LeatherCard)
                .border(1.dp, GoldBorderBrush, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                contentDescription = "Album artwork",
                tint = BrightGold,
                modifier = Modifier.size(112.dp)
            )
        }
        Spacer(Modifier.height(32.dp))
        Text(
            text = uiState.currentTitle,
            color = CreamText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = uiState.currentArtist,
            color = MutedGoldText,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(28.dp))
        Slider(
            value = uiState.progressFraction.coerceIn(0f, 1f),
            onValueChange = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                disabledThumbColor = BrightGold,
                disabledActiveTrackColor = BrightGold,
                disabledInactiveTrackColor = LeatherDark
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevious, modifier = Modifier.size(64.dp)) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = AntiqueGold, modifier = Modifier.size(40.dp))
            }
            IconButton(onClick = onPlayPause, modifier = Modifier.size(80.dp)) {
                Icon(
                    imageVector = if (uiState.isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                    contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                    tint = BrightGold,
                    modifier = Modifier.size(68.dp)
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(64.dp)) {
                Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = AntiqueGold, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun SettingsScreen(
    uiState: MyShitUiState,
    onAmpEnabledChange: (Boolean) -> Unit,
    onClipGuardChange: (Boolean) -> Unit,
    onMaxCapChange: (Int) -> Unit,
    onSubtitlesChange: (Boolean) -> Unit,
    onGesturesChange: (Boolean) -> Unit,
    onHeadsetControlsChange: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item { Text("SETTINGS", color = BrightGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) }
        item {
            SnorttivitiesCard {
                Text("AUDIO AMPLIFIER", color = AntiqueGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                SettingToggle("Enable Volume Amplifier", uiState.ampEnabled, onAmpEnabledChange)
                SettingToggle("Clip Guard Protection", uiState.clipGuardEnabled, onClipGuardChange)
                Spacer(Modifier.height(6.dp))
                Text("Max Volume Cap", color = MutedGoldText, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(125, 150, 200).forEach { cap ->
                        FilterChip(
                            selected = uiState.maxCapPercent == cap,
                            onClick = { onMaxCapChange(cap) },
                            label = { Text("$cap%") }
                        )
                    }
                }
            }
        }
        item {
            SnorttivitiesCard {
                Text("PLAYBACK & CONTROLS", color = AntiqueGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                SettingToggle("Video Subtitles / Captions", uiState.subtitlesEnabled, onSubtitlesChange)
                SettingToggle("Video Gesture Controls", uiState.gesturesEnabled, onGesturesChange)
                SettingToggle("Headset & Lock-Screen Controls", uiState.headsetControlsEnabled, onHeadsetControlsChange)
            }
        }
    }
}

@Composable
private fun TrackRow(track: AudioTrack, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LeatherCard)
            .border(1.dp, BurnishedGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.MusicNote, contentDescription = null, tint = AntiqueGold)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(track.title, color = CreamText, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = MutedGoldText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = BrightGold)
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = CreamText, fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = BrightGold, checkedTrackColor = RoyalPurple)
        )
    }
}

@Composable
fun SnorttivitiesCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LeatherCard)
            .border(1.dp, GoldBorderBrush, RoundedCornerShape(16.dp))
            .padding(14.dp),
        content = content
    )
}
