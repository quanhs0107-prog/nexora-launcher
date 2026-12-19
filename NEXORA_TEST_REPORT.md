# NEXORA_TEST_REPORT.md — Verification & ADB Report

- **Thiết bị mục tiêu:** Samsung Galaxy J2 Prime (`SM-G532F`, 1.5GB RAM / 8GB ROM, Android 6.0.1 API 23)
- **Trạng thái kiểm thử thực tế:** Trung thực 100% — môi trường web hiện tại **không có Android SDK / ADB / máy SM-G532F kết nối vật lý**.

## 1. Phần đã chạy & xác nhận tự động (Web & Logic)
| Hạng mục | Phương pháp | Kết quả |
| --- | --- | --- |
| Máy tính an toàn (không dùng `eval`) | `node:test` (`evaluateExpression`) | Đạt — ưu tiên toán tử, %, chia cho 0 |
| Tìm kiếm tiếng Việt không dấu | `node:test` (`filterApps`) | Đạt — "may tinh" khớp "Máy tính" |
| Bật/tắt & sắp xếp Widget Pager | `node:test` (`toggleWidget`, `reorderWidgets`) | Đạt — có bảo vệ biên danh sách |
| Ký & phát hiện giả mạo khung giao thức v1 | `node:test` (`createProtocolFrame`, `verifyProtocolFrame`) | Đạt — đổi payload bị từ chối |
| Giao diện One UI 8 Dark Mode & tiếng Việt Unicode | Trình duyệt Chromium thực tế | Đã kiểm tra bố cục desktop & mobile |

## 2. Checklist bắt buộc chạy trên J2 Prime thật (ADB)
Chưa có số liệu thật cho các dòng dưới đây — hãy chạy và điền kết quả sau khi build APK:

| Lệnh kiểm tra | Ngưỡng mục tiêu cho 1.5GB RAM | Kết quả thực tế trên SM-G532F |
| --- | --- | --- |
| `adb devices` | Hiện mã serial `SM-G532F` trạng thái `device` | *Chưa chạy (cần thiết bị thật)* |
| `adb install -r NEXORA_Launcher.apk` | Cài đặt thành công, APK < 1.5 MB | *Chưa chạy (cần build APK)* |
| `adb shell dumpsys meminfo com.nexora.launcher` | Total PSS < 45 MB khi ở màn hình chính | *Chưa chạy (cần thiết bị thật)* |
| `adb shell dumpsys window windows` | Không kẹt `overlay_lock_screen` sau khi mở khóa | *Chưa chạy (cần thiết bị thật)* |
| `adb logcat -s AndroidRuntime:E` | 0 crash khi mở Drawer / WebView / Lock Overlay / About | *Chưa chạy (cần thiết bị thật)* |
| Xác minh `onTrimMemory()` | Cache icon giảm & view overlay tự hủy | *Chưa chạy (cần thiết bị thật)* |
| Ghép đôi Bluetooth SPP / Wi-Fi LAN với S21 Ultra | Nhận thông báo, metadata nhạc, thời tiết, file | *Chưa chạy (cần 2 thiết bị thật)* |
