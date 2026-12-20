# Raphael AI — Lord of Wisdom

Raphael AI is a landscape-first Android AI assistant built with **Kotlin + Jetpack Compose**.  
It features a cosmic "magic circle" visual identity (black / deep green / gold), persistent local chat history, on-device tools, voice input/output, and a configurable OpenAI-compatible endpoint.

> Package: `com.aistudio.raphaelai.kvrtxm`  
> Min SDK: 24 (Android 7.0) • Target SDK: 35 • Version: 1.0 (1)

## Screenshots
The original design references included in the source:

| | |
|---|---|
| ![Reference 1](public/assets/aistudio/Screenshot_2026-12-19-04-44-28-61_40deb401b9ffe8e1df2f1cc5ba480b12_e892d463.jpg) | ![Reference 2](public/assets/aistudio/Screenshot_2026-12-19-04-51-14-67_40deb401b9ffe8e1df2f1cc5ba480b12_6afc4180.jpg) |

## Features
- **Home Core (animated):** Hardware-accelerated golden geometric Raphael magic circle with counter-rotating concentric rings, sacred runes, star lattices, orbiting particles, and a **Reduce Animations** option.
- **Chat & History:** Persistent Room conversation history, TTS reply playback, clipboard copy, and clear provider/error badges.
- **Skills:**
  - **Task Planner** — auto-generates steps & priorities.
  - **Web Research** — OkHttp plain-text extractor.
  - **Code Workbench** — offline/AI-assisted code workspace.
- **Memory Vault:** Persistent local memory records with categories, search, and pinning (injected into AI context).
- **Offline Tools:** Safe recursive-descent math evaluator, JSON validator/formatter, SHA-256 / SHA-1 / Base64 utilities, and unit converter.
- **Files:** Zero-permission Android Storage Access Framework (SAF) document importer, local text preview, and Send-to-Chat analysis.
- **Voice I/O:** Android `SpeechRecognizer` (STT) and `TextToSpeech` (TTS).
- **Providers / Settings:** Offline Local Engine and user-configured **OpenAI-compatible** endpoints with **Android Keystore AES-256-GCM** encrypted API key storage and live connection testing.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3, Compose BOM)
- **Architecture:** MVVM-style (`ViewModel` + Repository)
- **Persistence:** Room (chat, memory, skills) + local preferences store
- **Networking:** OkHttp + Retrofit + Moshi
- **Security:** Android Keystore (AES-256-GCM) for API credentials
- **Async:** Kotlin Coroutines / Flow
- **Build:** Gradle (AGP), KSP

## Project Structure
```text
app/src/main/java/com/example/
├── MainActivity.kt
├── core/
│   ├── preferences/SettingsStore.kt
│   ├── security/SecureCredentialStore.kt
│   ├── system/SystemTelemetry.kt
│   └── voice/VoiceController.kt
├── data/
│   ├── ai/            # AI models, providers, offline engine, web research
│   ├── db/            # Room entities/DAOs/database
│   └── repository/    # App repository
└── ui/
    ├── RaphaelApp.kt / RaphaelViewModel.kt
    ├── components/    # Magic-circle canvas, command bar, panels
    ├── screens/       # Home, Chat, Skills, Memory, Tools, Files, Settings
    └── theme/         # Color/Type/Theme
```

## Build the APK

### Option A — GitHub Actions (recommended)
This repo includes a workflow: `.github/workflows/build-apk.yml`.

1. Push to `main` (or run the workflow manually from the **Actions** tab).
2. The workflow builds a debug APK with JDK 17 + Android SDK 35.
3. Download the APK from:
   - the workflow **Artifacts** (`Raphael-AI-debug-apk`), or
   - the **Releases** page (`latest-apk`).

### Option B — Local (Android Studio / SDK)
Requirements: JDK 17, Android SDK Platform 35, Build-Tools 35.0.0.

```bash
gradle :app:assembleDebug
```

Output:
```text
app/build/outputs/apk/debug/app-debug.apk
```

> Note: the produced APK is **debug-signed** (for testing). For Play distribution, generate your own release keystore and configure signing.

## Download & install the verified APK

Get the only supported build from [Releases → latest-apk](https://github.com/omxreedit/Raphael-AI/releases/tag/latest-apk), asset **`Raphael-AI-debug.apk`** (about 17–19 MB).

Before publishing, CI verifies that the APK:
- passes `apksigner verify` with **v1 (JAR), v2 and v3** schemes,
- passes `zipalign -c -p 4`,
- contains all original entries (`classes.dex`, `resources.arsc`, fonts, …),
- **installs and launches on an Android 12 (API 31) emulator** with no fatal exception.

### "App not installed as package appears to be invalid"

This usually means one of the following:

1. **An older build with the same package is already installed.** Android refuses to update when the signing certificate differs. **Uninstall Raphael AI first**, then install the new APK.
2. **A partial/corrupt download.** Re-download the complete file and compare its size with the release asset. A half-downloaded APK cannot be parsed by the installer.
3. **A stale/renamed APK** (for example an old `app-debug.apk` copied from a previous build). Only use `Raphael-AI-debug.apk` from the `latest-apk` release.

On Realme/ColorOS, also allow **Install unknown apps** for the browser or file manager you use to open the APK.

## Permissions
- `INTERNET`, `ACCESS_NETWORK_STATE` — AI endpoint / web research
- `RECORD_AUDIO` — voice input (microphone feature is optional)

## Notes
- Built-in Gemini/Firebase AI Logic is disabled in this build (no Firebase config required).
- Imported files are handled via SAF; the app does not request broad storage permissions.

## License
No license file was included in the original source. Add a license before public redistribution if needed.
