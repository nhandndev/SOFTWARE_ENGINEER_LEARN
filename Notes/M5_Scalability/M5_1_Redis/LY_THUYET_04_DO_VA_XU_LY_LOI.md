# Lesson 04 · Làm sao biết cache có ích?

**Mục tiêu** · Biết nhìn số liệu và giải thích được chuyện gì xảy ra khi Redis không trả lời.

## Ba tình huống dễ lẫn

| Tình huống | App quan sát | Điều cần hiểu |
|---|---|---|
| Cache miss | Redis trả lời nhưng key vắng | App đọc nguồn và có thể nạp lại. |
| Timeout | App chờ quá lâu, chưa nhận kết quả đáng tin | Xử lý theo chính sách lỗi. Nếu fallback xuống DB, cần tính tới tải tăng đột ngột. |
| Redis thiếu bộ nhớ | Một số key có thể bị Redis loại theo policy | Key có thể mất trước khi TTL về 0. [Redis eviction](https://redis.io/docs/latest/develop/reference/eviction/). |

Một key được nhiều request đọc cùng lúc có thể hết hạn và khiến nhiều request đồng loạt xuống DB. Hiện tượng đó gọi là **cache stampede**. Ở module này chỉ cần nhận ra nguyên nhân và tác động.

## Cách so trước và sau

Chọn một API, giữ cùng dữ liệu, nơi chạy và tải. So hai lượt bật/tắt cache. Ghi riêng lượt cold cache và warm cache. Quan sát **p95 latency**, **hit rate** và **số query DB**. Với demo dùng nguồn RAM, dùng số log `SOURCE_READ` để đếm lượt đọc nguồn. Một request Postman chạy nhanh chỉ cho thấy kết quả của lần đó.

**Tự kiểm** · Bật cache thì số query DB giảm, nhưng p95 lại tăng. Có thể kết luận gì? → Cache giảm lượt đọc DB trong lần đo đó. Cần kiểm chi phí gọi Redis, serialize và thời gian chờ để giải thích latency. Cache có thể mang ít lợi ích khi đọc nguồn vốn đã rất nhanh.

[Bản chi tiết Lesson 04](LESSON_04_MEASUREMENT_FAILURES.md) · [Lab Redis Cloud](LAB_A_REDIS_CLOUD.md) · [Lab AWS](LAB_B_AWS_ELASTICACHE.md)
