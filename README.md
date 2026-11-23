# my-snorttivities
My Shit (com.snorttivities.myshit)


My Shit (com.snorttivities.myshit) is a native Android all-in-one media suite built around the Snorttivities luxury dark aesthetic—combining local music and video playback, a native 200% hardware-safe audio amplifier, streaming/downloads, synced watch parties, and a multitrack recording studio under one roof.
Look & Layout
The UI uses a dark leather, antique-gold, and royal purple visual identity designed for high contrast and one-handed control. Every screen lives inside a persistent shell so playback never gets buried:
 * Persistent Top Hero Banner: Sits on a dark leather surface with a burnished gold bottom divider. It features a left hamburger dropdown menu (quick-jumping to all 8 modules), a centered "MY SHIT" wordmark paired with a circular gold-bordered "TJ" crest and "— SNORTTIVITIES —" subtitle, and a right Settings gear.
 * Card & Tile Styling: Cards, quick-access tiles, dropdowns, and track rows use deep plum-black surfaces (Leather Card) framed by a metallic antique-gold gradient border with rounded corners.
 * Stationary Bottom Now Playing Bar: Anchored at the bottom of every screen with a 3dp glowing purple progress strip running across the top edge. It shows the active track title, artist, Previous / Play-Pause / Next controls, and a live clickable AMP boost badge that changes color as you push volume past 100%.
Color Palette
| Color Name | Hex Code | Where It's Used |
|---|---|---|
| Obsidian | #07050A | Main app background, status bar, and system navigation bar |
| Leather Dark | #120D18 | Top hero banner, bottom Now Playing bar, and slider tracks |
| Leather Card | #1A1224 | Quick-access tiles, track rows, search bar, and dropdown menus |
| Antique Gold | #D4AF37 | Primary icons, section headers, and metallic border gradients |
| Bright Gold | #F3D578 | "MY SHIT" title, TJ crest, active play/pause button, and highlights |
| Burnished Gold | #8C6B1F | Subtle dividers, unfocused input borders, and gold gradient shadows |
| Royal Purple | #8A2BE2 | Action buttons ("Scan Audio"), active switches, and standard AMP boost |
| Neon Purple | #B54CFF | Progress bar glow and active boost meter (101%–150%) |
| Overdrive Magenta | #FF2E93 | High-boost overdrive indicator and AMP pill above 150% (up to 200%) |
| Cream Text | #F5EEDB | Track titles, menu labels, and primary readable text |
| Muted Gold Text | #B8A67D | Artist names, subtitles, and helper text |
Core Features (Built in Phases 1 & 2)
 * Home Hub: Includes a library search bar, a 2×2 gold-bordered Quick Access grid (Music, Video, Downloads, Studio), and a live Recently Played track feed.
 * Local Music Library & Background Playback: Scans your device's local audio (MP3, FLAC, OGG, WAV, AAC) via MediaStore and plays through Jetpack Media3 (PlaybackService) with full background playback, lock-screen controls, and headset/Bluetooth button support.
 * Native 200% Audio Amplifier (AudioAmpEngine.java):
   * 0%–200% Volume Boost: Smooth slider plus quick-tap presets (100%, 125%, 150%, MAX), routing 101%–200% through Android's LoudnessEnhancer (up to +10 dB).
   * Clip Guard Limiter: Uses Android DynamicsProcessing to cap audio peaks and protect phone speakers or headphones from distortion when boosted.
   * 5-Band Equalizer: One-tap sound profiles including Flat, NOLA Bounce, Velvet Lounge, and Bass Boost.
 * Settings Panel: Master switches for the Volume Amplifier, Clip Guard Protection, a configurable Max Volume Cap (125%, 150%, or 200%), plus toggles for Video Subtitles, Video Gestures, and Headset/Lock-Screen controls.
Planned Modules (Phases 3–5)
These routes are already wired into the navigation menu and manifest intents, ready to be stacked on top of the starter build:
 * Video Player (Phase 3): Local MP4/MKV/AVI/MOV/TS/M2TS playback with screen rotation, aspect-ratio cycling (FIT, FILL, ZOOM, 16:9), embedded captions/subtitles, and on-screen touch gestures (double-tap left/right for ±10s seek, left vertical drag for brightness, right vertical drag for 0%–200% volume boost).
 * Snorttivities Home-Screen Widget (Phase 3): A Jetpack Glance widget styled in dark leather, antique gold, and royal purple showing current track info and live playback controls right on your Android home screen.
 * Streamer & Downloads Vault (Phase 4): Paste or share links directly into My Shit (already registered via Android's Share menu) for in-app playback and background WorkManager offline downloads with pause/resume and progress tracking.
 * Watch Together (Phase 5): Private synced watch rooms (via myshit://watch invite links) with a 3-2-1 start countdown, host playback controls, and in-room chat.
 * Multitrack Studio — TJ (Phase 5): A 5-track mobile audio recorder and mixer with per-track volume faders, built-in metronome, and WAV mixdown export.
Would you like to tweak any of the colors, branding, or module features before we build out Phase 3?
