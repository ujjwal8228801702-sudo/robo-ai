# ROBO AI

Free Android voice-assistant starter project.

## Features
- Hindi voice input using Android SpeechRecognizer.
- Hindi text-to-speech replies.
- Launch YouTube.
- Browse and launch installed apps and games.
- Open Wi-Fi, Bluetooth and system settings.
- Basic local commands: time and date.
- Offline-preferred speech recognition (requires downloaded offline Hindi speech data and provider support).

## Build APK using GitHub Actions
1. Open the Actions tab.
2. Run "Build ROBO AI APK" or push a commit to main.
3. Open the successful workflow run and download the ROBO-AI-debug artifact.
4. Extract the artifact ZIP and install app-debug.apk.

## Offline limits
Offline speech recognition depends on the speech service and downloaded language pack on the phone. YouTube and online games require internet. This starter does not yet include a full offline LLM or ChatGPT-like online AI backend.
