# NEXORA_API.md — Connect Core Internal API

## 1. Lớp chính: `NexoraConnectCore`
Package: `com.nexora.launcher.connect.NexoraConnectCore`

### Hằng số
- `PROTOCOL_VERSION = 1`
- `DEFAULT_LAN_PORT = 49210`
- `SPP_UUID = "6d4f8c2a-3b91-4f6b-9f1a-88e2c1b0a501"`

### Phương thức công khai
| Phương thức | Mô tả |
| --- | --- |
| `getInstance(Context ctx)` | Trả về singleton dùng `ApplicationContext` (tránh leak Activity). |
| `setListener(StateListener l)` | Nhận trạng thái `DISCONNECTED`, `PAIRING`, `CONNECTED_BT`, `CONNECTED_WIFI`. |
| `buildSignedFrame(type, transport, payload)` | Tạo khung JSON v1 có `seq`, `ts` và chữ ký `HmacSHA256`. |
| `verifyFrame(JSONObject frame)` | Kiểm tra phiên bản giao thức và tính toàn vẹn HMAC trước khi xử lý. |
| `shutdown()` | Hủy `ExecutorService`, xóa khóa phiên, đưa trạng thái về ngắt kết nối. |

## 2. Intent / Broadcast nội bộ (Launcher UI)
Các widget cập nhật nhẹ qua callback trực tiếp thay vì đăng ký nhiều global receiver:
- `com.nexora.action.NOTIF_UPDATED` — extras: `app`, `title`, `body`, `time`.
- `com.nexora.action.MEDIA_UPDATED` — extras: `title`, `artist`, `playing`.
- `com.nexora.action.WEATHER_UPDATED` — extras: `city`, `tempC`, `condition`, `humidity`.
- `com.nexora.action.FILE_RECEIVED` — extras: `name`, `sizeBytes`, `path`.

## 3. Mã lỗi giao thức
| Mã | Tên | Ý nghĩa |
| --- | --- | --- |
| `E_VER_01` | `UNSUPPORTED_VERSION` | Khung không có `v = 1`. |
| `E_AUTH_02` | `BAD_SIGNATURE` | Chữ ký HMAC không khớp hoặc chưa ghép đôi. |
| `E_PAIR_03` | `INVALID_PIN` | Mã PIN 6 số không đúng. |
| `E_STOR_04` | `INSUFFICIENT_STORAGE` | Bộ nhớ 8GB còn trống dưới ngưỡng an toàn (150 MB). |
| `E_MEM_05` | `LOW_MEMORY_PAUSE` | Máy đang cạn RAM, tạm dừng truyền file. |
