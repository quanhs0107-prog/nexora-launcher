# NEXORA_PROTOCOL.md — Connect Core Protocol Specification (v1)

- **Thương hiệu:** NEXORA | designed by quan
- **Phiên bản giao thức:** `v1` (`PROTOCOL_VERSION = 1`)
- **Thiết bị đích:** Samsung Galaxy J2 Prime (`SM-G532F`, Android 6.0.1 API 23) ⇄ Samsung Galaxy S21 Ultra (Companion)

## 1. Lớp truyền tải (Transports)
| Transport ID | Giao thức | Cổng / UUID | Ghi chú |
| --- | --- | --- | --- |
| `bluetooth_spp` | Bluetooth RFCOMM SPP | `6d4f8c2a-3b91-4f6b-9f1a-88e2c1b0a501` | Ưu tiên khi không có Wi-Fi chung |
| `wifi_lan` | Local TCP Socket (UTF-8 NDJSON) | `TCP 49210` | Ưu tiên khi gửi file hoặc metadata tốc độ cao |

## 2. Cấu trúc khung bản tin (Frame Format)
Mỗi khung là một dòng JSON kết thúc bằng `\n`:

```json
{
  "v": 1,
  "seq": 42,
  "ts": 1766000000000,
  "type": "NOTIF_PUSH",
  "transport": "wifi_lan",
  "from": "S21_ULTRA",
  "payload": {
    "app": "Zalo",
    "title": "Minh Anh",
    "body": "Tối nay qua test bản Launcher mới nhé!"
  },
  "sig": "<hex-hmac-sha256>"
}
```

## 3. Quy trình ghép đôi & xác thực (Pairing)
1. J2 Prime sinh mã PIN ngẫu nhiên 6 chữ số (`pairing_code`) và hiển thị trên widget **Kết nối thiết bị**.
2. S21 Ultra gửi `PAIR_REQ` kèm `deviceName`, `nonce` và `pairingCodeHash`.
3. J2 Prime đối chiếu mã PIN; nếu hợp lệ thì suy dẫn `sessionKey` (SHA-256 của `pairingCode + nonceA + nonceB`) và phản hồi `PAIR_ACK`.
4. Từ khung tiếp theo, mọi bản tin đều bắt buộc ký `HMAC-SHA256` (`sig`) và kiểm tra bằng so sánh hằng thời gian (`constantTimeEquals`).
5. `seq` tăng đơn điệu để chống replay attack trong cùng phiên kết nối.

## 4. Danh sách loại bản tin (`type`)
- `PAIR_REQ` / `PAIR_ACK` — Thiết lập khóa phiên giữa hai máy.
- `HEARTBEAT` — Kiểm tra sống mỗi 30s khi màn hình chính đang hiển thị.
- `NOTIF_PUSH` — Chuyển tiếp thông báo từ S21 Ultra sang widget Thông báo.
- `MEDIA_META` — Cập nhật bài hát, nghệ sĩ, trạng thái phát/dừng.
- `WEATHER_SYNC` — Gửi nhiệt độ, mô tả thời tiết, độ ẩm, tốc độ gió.
- `FILE_META` / `FILE_ACK` — Khai báo tên file, dung lượng, thư mục `NEXORA_Inbox` và xác nhận nhận xong.
- `DISCONNECT` — Đóng kết nối an toàn và xóa khóa phiên khỏi RAM.

## 5. Giới hạn bảo vệ bộ nhớ 1.5GB RAM / 8GB ROM
- Kích thước tối đa một khung metadata: `16 KB`.
- Dung lượng file nhận mỗi lượt khuyến nghị: `≤ 25 MB` (ghi trực tiếp luồng vào `/NEXORA_Inbox`, không giữ toàn bộ byte array trong RAM).
- Không duy trì kết nối khi `onTrimMemory(TRIM_MEMORY_COMPLETE)` được hệ thống gọi.
