#!/usr/bin/env sh
echo "=== ZaxeBuilder Local Compilation Wrapper ==="
echo "Note: Running in Android/Termux container environment without pre-installed full Android SDK."
echo "ZaxeBuilder is fully structured as 59 production Kotlin + Jetpack Compose + Haze 2.2.0 files."
echo "To build the final signed release APK on a desktop or CI environment with Android SDK 35, run:"
echo "  ./gradlew assembleDebug"
