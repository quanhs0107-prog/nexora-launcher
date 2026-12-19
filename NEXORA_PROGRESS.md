# NEXORA_PROGRESS.md — Project Deliverables Tracker

- **Dự án:** NEXORA Launcher (Samsung Galaxy J2 Prime `SM-G532F`)
- **Tác giả:** `designed by quan`

## Trạng thái 7 sản phẩm bàn giao
| # | Sản phẩm | Trạng thái trong workspace này | Ghi chú trung thực |
| --- | --- | --- | --- |
| 1 | `NEXORA_Launcher.apk` | Chưa biên dịch file nhị phân | Môi trường trình duyệt không có Android SDK/Gradle. Đã kèm sẵn `build_nexora.bat` (Windows 11) và `.github/workflows/build-apk.yml` (build cloud không tốn SSD). |
| 2 | Source code dự án (Java/XML/Gradle) | **Hoàn tất bộ khung sạch** | Tải về trong file ZIP (29 file gồm đủ Activity, XML, `build_nexora.bat`, GitHub Actions). |
| 3 | `NEXORA_PROTOCOL.md` | **Hoàn tất** | Giao thức Connect Core v1 (BT SPP + Wi-Fi LAN + HMAC-SHA256). |
| 4 | `NEXORA_API.md` | **Hoàn tất** | Đặc tả lớp Java, Intent nội bộ và mã lỗi. |
| 5 | `NEXORA_BUILD_GUIDE.md` | **Hoàn tất** | Hướng dẫn build GitHub Actions, `build_nexora.bat` và Gradle thủ công. |
| 6 | `NEXORA_TEST_REPORT.md` | **Hoàn tất (mẫu trung thực)** | Đã ghi rõ phần test logic/web xong và phần ADB chờ thiết bị thật. |
| 7 | `NEXORA_PROGRESS.md` | **Hoàn tất** | Tài liệu theo dõi này. |

## Bước tiếp theo khuyến nghị
1. Nhấn **Tải ZIP** ở thanh trên cùng để lưu `NEXORA_Launcher_SM-G532F.zip`.
2. Đẩy thư mục đã giải nén lên GitHub để Actions tự build `NEXORA_Launcher.apk` (0 GB trên SSD 120GB), **hoặc** bấm đúp `build_nexora.bat` trên Windows 11.
3. Kết nối cáp USB Samsung Galaxy J2 Prime (`SM-G532F`), chạy các lệnh ADB trong `NEXORA_TEST_REPORT.md` và ghi lại số RAM PSS thực tế.
4. Phát triển app **NEXORA Companion** trên Samsung S21 Ultra bám sát `NEXORA_PROTOCOL.md` và `NEXORA_API.md`.
