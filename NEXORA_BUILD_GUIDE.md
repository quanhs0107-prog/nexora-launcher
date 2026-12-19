# NEXORA_BUILD_GUIDE.md — Lightweight Windows 11 Build Guide

Dành cho máy tính **Windows 11, i7 Gen 7, RAM 8GB, SSD 120GB (trống 15–30GB)**.
**Không cần cài Android Studio** (tiết kiệm ~8–12GB dung lượng ổ đĩa).

## 1. Thành phần tối thiểu cần cài (~1.2 GB tổng)
1. **JDK 17 (Eclipse Temurin)**: Cài vào `C:\Tools\jdk-17`, đặt `JAVA_HOME`.
2. **Android SDK Command-Line Tools**: Giải nén vào `C:\Android\cmdline-tools\latest`, đặt `ANDROID_HOME=C:\Android`.
3. **Chỉ tải đúng gói cần thiết bằng `sdkmanager`:**
   ```powershell
   sdkmanager --licenses
   sdkmanager "platform-tools" "platforms;android-33" "build-tools;33.0.2"
   ```
4. **Gradle 8.2** (hoặc chạy bằng Gradle Wrapper nếu đã có mạng).

## 2. Quy trình build `NEXORA_Launcher.apk`
Giải nén gói source `NEXORA_Launcher_SM-G532F.zip` rồi chọn 1 trong 2 cách nhanh nhất:

- **Cách A — GitHub Actions (khuyên dùng, tốn 0 GB trên SSD 120GB):** Đẩy thư mục đã giải nén lên repository GitHub, mở tab **Actions**, chạy workflow **Build NEXORA_Launcher.apk** (`.github/workflows/build-apk.yml`), sau đó tải artifact `NEXORA_Launcher.apk` đã ký sẵn về máy.
- **Cách B — Windows 11 một chạm (`build_nexora.bat`):** Giải nén vào `C:\Projects\NEXORA_Launcher`, đảm bảo đã đặt `ANDROID_HOME` và có `gradle` trong `PATH`, rồi bấm đúp `build_nexora.bat`.

Hoặc chạy thủ công bằng dòng lệnh:

```powershell
cd C:\Projects\NEXORA_Launcher
gradle assembleRelease --no-daemon --max-workers=2
```

> Cờ `--no-daemon --max-workers=2` giúp tránh chiếm RAM trên máy 8GB.

APK chưa ký xuất ra tại:
`app\build\outputs\apk\release\app-release-unsigned.apk`

## 3. Ký APK (debug hoặc keystore cá nhân)
```powershell
keytool -genkeypair -v -keystore nexora.jks -keyalg RSA -keysize 2048 -validity 10000 -alias nexora
apksigner sign --ks nexora.jks --out NEXORA_Launcher.apk app\build\outputs\apk\release\app-release-unsigned.apk
```

## 4. Cài đặt & kiểm tra trên Samsung Galaxy J2 Prime (SM-G532F)
```powershell
adb devices
adb install -r NEXORA_Launcher.apk
adb shell dumpsys meminfo com.nexora.launcher
adb shell dumpsys window windows | findstr nexora
adb logcat -s NexoraLauncher NexoraConnect AndroidRuntime:E
```

## 5. Mẹo giải phóng ổ cứng sau khi build
- Chạy `gradle --stop` và xóa `%USERPROFILE%\.gradle\caches` nếu SSD báo đầy.

## 6. Cấu hình tối ưu tối đa đã tích hợp sẵn cho SM-G532F
- **ABI & Ngôn ngữ:** Chỉ đóng gói `armeabi-v7a` (32-bit MT6737T) và `resConfigs "vi", "en"`.
- **R8 / ProGuard:** `minifyEnabled true`, `shrinkResources true`, `-optimizationpasses 3`, `-repackageclasses 'nx'`, xóa sạch `Log.d/v/i`.
- **RAM 1.5GB:** Trần `LruCache` tự hạ xuống **2MB** khi `isLowRamDevice() == true`, hỗ trợ decode icon `RGB_565` (giảm 50% bộ nhớ bitmap), tắt animation thừa trong Ultra-Lite Mode.
- **WebView chống leak:** Tắt DOM Storage / Database / Geolocation, hỗ trợ chặn ảnh mạng, tách `ViewParent` và gọi `freeMemory()` trước `destroy()`.
- **Connect Core:** Không mở thread nền cho tới khi ghép đôi, chặn khung > `16 KB`, kiểm tra trống bộ nhớ trong `>= 150 MB` qua `StatFs`.
