#!/bin/bash
set -e

echo "=== Configuring Android SDK licenses ==="
yes | sdkmanager --licenses > /dev/null 2>&1 || true

echo "=== Verifying Android SDK ==="
sdkmanager --list | head -20 || true

echo "=== Android SDK Root: $ANDROID_SDK_ROOT ==="
ls -la $ANDROID_SDK_ROOT

echo "=== Setup complete ==="
echo "To build the APK:"
echo "  cd /workspaces/CircuitWiringSimulator"
echo "  ./gradlew assembleDebug"
echo ""
echo "The APK will be at:"
echo "  app/build/outputs/apk/debug/app-debug.apk"
