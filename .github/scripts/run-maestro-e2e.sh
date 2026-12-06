#!/usr/bin/env bash
set -euo pipefail

APP_ID="io.appfactory.ironrack"
LOCALES=("en" "es" "pt-BR" "fr" "de" "it" "ja" "ko" "zh-CN" "hi" "id" "tr" "ar")

mkdir -p maestro-artifacts/buttons maestro-artifacts/i18n

echo "Installing Maestro CLI..."
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$HOME/.maestro/bin:$PATH"
maestro --version

APK=$(find app/build/outputs/apk/foss/debug -name "*.apk" | head -n 1)
echo "Installing $APK (expected package: $APP_ID)..."
adb install -r "$APK"

# Verify actual installed package matches APP_ID
if ! adb shell pm list packages | grep -q "package:${APP_ID}$"; then
  echo "::error::Installed APK package ID does not match $APP_ID"
  adb shell pm list packages | grep ironrack || true
  exit 1
fi

# Clear logcat buffer before E2E run for strict 0-crash assertion
adb logcat -c

# Start background screen recording (max 180s) for PR visual review
adb shell screenrecord --time-limit 180 /sdcard/maestro-run.mp4 &
REC_PID=$!

MAESTRO_EXIT=0
if [ -d ".maestro" ] && [ -n "$(find .maestro -maxdepth 1 \( -name '*.yaml' -o -name '*.yml' \))" ]; then
  rm -rf maestro-artifacts/raw-buttons maestro-artifacts/debug
  maestro test .maestro/ \
    --format junit \
    --output maestro-artifacts/maestro-report.xml \
    --test-output-dir maestro-artifacts/raw-buttons \
    --debug-output maestro-artifacts/debug || MAESTRO_EXIT=$?
  find maestro-artifacts/raw-buttons maestro-artifacts/debug "$HOME/.maestro/tests" \
    -type f -name '[0-9][0-9]_*.png' -exec cp -f {} maestro-artifacts/buttons/ \; 2>/dev/null || true
else
  echo "::error::No .maestro/*.yaml flows found!"
  MAESTRO_EXIT=1
fi

adb exec-out screencap -p > maestro-artifacts/final-screen.png || true
adb shell pkill -2 screenrecord || true
wait "$REC_PID" || true
sleep 2
adb pull /sdcard/maestro-run.mp4 maestro-artifacts/maestro-run.mp4 || true

# Run 13-language real emulator screenshot sweep
echo "=== Starting 13-Locale Real Emulator Screenshot Sweep ==="
adb shell pm clear "$APP_ID" || true
I18N_EXIT=0
for LOCALE in "${LOCALES[@]}"; do
  echo "--- Testing locale: $LOCALE ---"
  adb shell am force-stop "$APP_ID" || true
  adb shell cmd locale set-app-locales "$APP_ID" --locales "$LOCALE"
  ACTUAL_LOCALE=$(adb shell cmd locale get-app-locales "$APP_ID" | tr -d '\r')
  echo "Applied per-app locale: $ACTUAL_LOCALE"

  rm -rf maestro-artifacts/raw-i18n
  maestro test .github/scripts/maestro-i18n-capture.yaml \
    --test-output-dir maestro-artifacts/raw-i18n || I18N_EXIT=$?

  HOME_SHOT=$(find maestro-artifacts/raw-i18n maestro-artifacts/i18n "$HOME/.maestro/tests" -type f -name 'tmp_01_home.png' 2>/dev/null | head -n 1 || true)
  SETTINGS_SHOT=$(find maestro-artifacts/raw-i18n maestro-artifacts/i18n "$HOME/.maestro/tests" -type f -name 'tmp_02_settings.png' 2>/dev/null | head -n 1 || true)
  if [ -n "$HOME_SHOT" ] && [ -f "$HOME_SHOT" ]; then
    mv -f "$HOME_SHOT" "maestro-artifacts/i18n/${LOCALE}_01_home.png"
  else
    echo "::warning::tmp_01_home.png not found for locale $LOCALE"
  fi
  if [ -n "$SETTINGS_SHOT" ] && [ -f "$SETTINGS_SHOT" ]; then
    mv -f "$SETTINGS_SHOT" "maestro-artifacts/i18n/${LOCALE}_02_settings.png"
  else
    adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_02_settings.png" || true
  fi
  rm -rf maestro-artifacts/raw-i18n "$HOME/.maestro/tests"
done

# Clean up raw maestro output dirs before artifact upload
rm -rf maestro-artifacts/raw-buttons

# Reset app locale back to system default
adb shell cmd locale set-app-locales "$APP_ID" --locales "" || true

# Generate contact sheets using Pillow
echo "=== Generating Contact Sheets ==="
python3 -c "import PIL" 2>/dev/null || python3 -m pip install --quiet pillow
python3 .github/scripts/generate_contact_sheets.py

BUTTON_COUNT=$(find maestro-artifacts/buttons -name '*.png' | wc -l)
I18N_COUNT=$(find maestro-artifacts/i18n -name '*.png' | wc -l)
echo "Button screenshots count: $BUTTON_COUNT"
echo "i18n screenshots count: $I18N_COUNT"
if [ "$MAESTRO_EXIT" -eq 0 ] && [ "$BUTTON_COUNT" -lt 50 ]; then
  echo "::error::Expected at least 50 button screenshots, found $BUTTON_COUNT"
  exit 1
fi
if [ "$I18N_COUNT" -lt 26 ]; then
  echo "::error::Expected 26 i18n screenshots (13 locales x 2), found $I18N_COUNT"
  exit 1
fi

# Capture full logcat and assert zero fatal crashes for our app package
adb logcat -d > maestro-artifacts/logcat.txt || true
CRASH_HITS=$(grep -E "FATAL EXCEPTION|Process: ${APP_ID}|ANR in ${APP_ID}" maestro-artifacts/logcat.txt || true)
if echo "$CRASH_HITS" | grep -q "$APP_ID"; then
  echo "::error::Logcat 0-crash assertion FAILED for $APP_ID!"
  grep -A 25 -E "FATAL EXCEPTION|ANR in ${APP_ID}" maestro-artifacts/logcat.txt | head -n 80
  exit 1
fi
echo "PASS: Logcat 0-crash assertion verified for $APP_ID."

if [ "$MAESTRO_EXIT" -ne 0 ] || [ "$I18N_EXIT" -ne 0 ]; then
  exit 1
fi
