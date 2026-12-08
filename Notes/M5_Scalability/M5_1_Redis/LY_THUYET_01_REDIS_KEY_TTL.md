# Lesson 01 · Redis đang giữ gì?

**Mục tiêu** · Nhìn một Redis key và giải thích được dữ liệu nó giữ, nơi dữ liệu gốc nằm và khi nào bản cache hết hạn.

## Redis đứng ở đâu?

Trong shopcore, giá thật của Product 42 nằm trong PostgreSQL. Nếu nhiều request đọc lại cùng dữ liệu, ứng dụng có thể lưu kết quả đã đọc vào Redis để dùng cho lần sau. Mất key cache thì app vẫn có thể dựng lại từ PostgreSQL. Việc dùng Redis như cache là lựa chọn của thiết kế này.

## Key, String và Hash

| Thuật ngữ | Ví dụ | Dùng khi |
|---|---|---|
| Key | `shopcore:dev:products:42` | Ứng dụng cần địa chỉ để tìm bản cache. Prefix giúp phân biệt app/môi trường. |
| String | JSON `{"id":42,"price":250000}` | Đọc hoặc ghi nguyên kết quả, ví dụ nguyên response DTO. |
| Hash | Field `name` và `price` trong cùng key | Cần thao tác từng field bằng các lệnh Hash. |

## TTL

TTL là thời gian còn lại trước khi key hết hạn. Đặt TTL 60 giây nghĩa là key có thể được dùng trong khoảng đó nếu vẫn tồn tại. Khi key hết hạn, lượt đọc tiếp theo gặp miss và app có thể nạp lại. Redis không nhận được thay đổi giá từ PostgreSQL chỉ vì key có TTL. Khi kiểm bằng CLI, `TTL = -1` là còn key nhưng chưa đặt hạn, `-2` là không thấy key. [Redis TTL](https://redis.io/docs/latest/commands/ttl/).

**Tự kiểm** · PostgreSQL đang có giá 300000 nhưng cache còn giá 250000 và TTL 30 giây. Nếu app vẫn đọc key, nó có thể trả giá nào? → **250000**, cho tới khi cache được thay hoặc bỏ. Bài 03 giải thích cách xử lý khi giá thay đổi.

[Bản chi tiết Lesson 01](LESSON_01_REDIS_KEYS_TYPES_TTL.md) · [Lesson 02 ngắn](LY_THUYET_02_CACHE_ASIDE_SPRING.md)
