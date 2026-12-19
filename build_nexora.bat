@echo off
setlocal
echo === NEXORA Launcher Builder (SM-G532F) ===
if not defined ANDROID_HOME (
  echo [LOI] Chua dat bien moi truong ANDROID_HOME.
  echo Hay xem NEXORA_BUILD_GUIDE.md de cai JDK 17 + Android SDK Command-Line Tools.
  pause
  exit /b 1
)
where gradle >nul 2>nul
if errorlevel 1 (
  echo [LOI] Khong tim thay Gradle trong PATH.
  pause
  exit /b 1
)
gradle assembleRelease --no-daemon --max-workers=2
if errorlevel 1 (
  echo [LOI] Build that bai.
  pause
  exit /b 1
)
if not exist nexora.jks (
  keytool -genkeypair -v -keystore nexora.jks -keyalg RSA -keysize 2048 -validity 10000 -alias nexora -dname "CN=NEXORA,O=quan,C=VN" -storepass nexora123 -keypass nexora123
)
"%ANDROID_HOME%\build-tools\33.0.2\apksigner.bat" sign --ks nexora.jks --ks-pass pass:nexora123 --key-pass pass:nexora123 --out NEXORA_Launcher.apk app\build\outputs\apk\release\app-release-unsigned.apk
echo [OK] Da xuat file: NEXORA_Launcher.apk
pause
