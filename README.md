# My Shit — Snorttivities Media Suite

Native Android project (`com.snorttivities.myshit`) using Kotlin, Jetpack Compose, Jetpack Media3, and a Java audio-effects engine.

## Included project areas
- Snorttivities-themed Compose interface and navigation
- Local audio and video library screens backed by MediaStore
- Media3 background playback service and player controls
- Audio effects engine with LoudnessEnhancer, device Equalizer, and DynamicsProcessing limiter where supported
- Direct media URL playback and Android DownloadManager downloads
- Home-screen playback widget
- Watch Together and Multitrack Studio interface prototypes

## Important implementation status
Some screens are prototypes, not finished production features:
- **Streamer:** supports direct media-file/stream URLs. It does not extract media from arbitrary webpages, bypass DRM, or download from every streaming site.
- **Watch Together:** room code, countdown, and chat are local UI state only. There is no network room service or cross-device synchronization.
- **Studio:** track controls are UI state only. Real microphone recording, multitrack audio processing, and WAV export are not implemented yet.
- **Video:** local video playback is implemented in the screen, but should be device-tested.

## Build
- Android Studio with JDK 17
- Android Gradle Plugin 8.7.2 / Gradle 8.9
- `compileSdk = 35`, `minSdk = 26`

The repository currently does **not** include the Gradle Wrapper (`gradlew`, `gradlew.bat`, or `gradle/wrapper/gradle-wrapper.jar`). The GitHub Actions workflow installs Gradle 8.9 directly. Add a wrapper before expecting `./gradlew` builds locally.

## Permissions
The app requests the media permissions needed to scan local audio and video. Microphone permission is requested when entering the Studio recording control.
