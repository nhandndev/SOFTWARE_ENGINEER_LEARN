# M5-1 · Redis & Caching · Kiểm tra theo luồng triển khai

**TU_DUY_RONG · 8 câu × 5đ = 40đ · Đạt từ 34/40.** Khoảng 45 phút. Dùng lời hoặc pseudocode. Các câu độc lập và có đủ dữ kiện. Có thể làm trên tình huống mô phỏng khi chưa tạo cloud resource.

Đọc [bài Spring Boot](../../Notes/M5_Scalability/M5_1_Redis/THUC_HANH_SPRING_BOOT.md), [Lab A](../../Notes/M5_Scalability/M5_1_Redis/LAB_A_REDIS_CLOUD.md) và [Lab B](../../Notes/M5_Scalability/M5_1_Redis/LAB_B_AWS_ELASTICACHE.md) trước khi làm.

## Câu 1 — Đọc log để phân biệt hit và miss

`productLists::all` chưa có. GET A trả 250000 và log SOURCE_READ. GET B gọi ngay sau đó, trả cùng giá và chẳng thêm log. Mỗi key có TTL 60 giây. Kể Spring Cache làm gì ở A và B, ai gọi nguồn dữ liệu, và sau khi key hết hạn GET C làm gì.

**Trả lời:**


## Câu 2 — Chọn String, Hash và đọc TTL

App muốn đọc hoặc ghi nguyên một JSON danh sách Product. Một cấu hình khác cần sửa riêng field `color` của một object mà không thay cả object. Chọn String hoặc Hash cho mỗi trường hợp và giải thích. Khi kiểm một key, `TTL` lần lượt trả 19, -2 và -1 ở ba môi trường khác nhau. Nêu ý nghĩa từng giá trị.

**Trả lời:**


## Câu 3 — Giá cũ sau PUT

Cache đang có Product 42 giá 250000 trong danh sách. PUT cập nhật lên 300000, TTL còn 45 giây. Có hai key: `products::42` và `productLists::all`. Giải thích vì sao chỉ xóa key chi tiết chưa đủ, danh sách cần làm mới khi nào nếu DB dùng transaction, và GET ngay sau invalidation làm gì. Nếu sau này list có page/size/sort thì key chỉ có `all` gây lỗi gì?

**Trả lời:**


## Câu 4 — Tìm proxy trong luồng code

Đọc hai lời gọi giả định khi caching đã bật: (A) Controller gọi `catalog.list()` trên bean Spring. (B) Một method khác bên trong Catalog gọi `this.list()`. `list()` public, gắn `@Cacheable`. Trường hợp nào qua interceptor mặc định? Nếu B cũng cần cache, đề xuất thay đổi cấu trúc nhỏ và giải thích lý do.

**Trả lời:**


## Câu 5 — Redis Cloud

Máy bạn đã lấy host và port từ mục Connect. CLI trả `WRONGPASS`. Bạn cần thử lại những thông tin nào? Nếu dùng Free Essentials theo lab, demo nên dùng dữ liệu gì và vì sao? Sau khi CLI trả PONG, cần thêm bằng chứng nào để thấy Spring Boot thật sự ghi và đọc cache?

**Trả lời:**


## Câu 6 — ElastiCache trong VPC

Mac mở được AWS Console nhưng kết nối endpoint ElastiCache node-based timeout. EC2 app cùng VPC, có SG app. Cache có SG riêng và yêu cầu TLS + AUTH. Nêu từ máy nào bạn nên test tiếp, cache SG mở TCP port nào cho nguồn nào, rồi cách phân biệt lỗi mạng, lỗi TLS và lỗi AUTH.

**Trả lời:**


## Câu 7 — Đo hiệu quả và xử lý outage

Đồng đội so một request cold Redis Cloud từ laptop với một request warm ElastiCache từ EC2 rồi kết luận nhà cung cấp B nhanh hơn. Chỉ ra dữ kiện lệch và thiết kế lại phép đo để biết cache giúp **cùng một backend** ra sao. Nêu hai số liệu theo dõi và một rủi ro nếu Redis outage khiến mọi request quay về DB.

**Trả lời:**


## Câu 8 — Chọn cấu hình và dọn tài nguyên

Bạn chuyển từ Lab A sang Lab B, giữ nguyên API và logic Service. Nêu thông tin kết nối phải thay, lý do chọn node-based cluster mode disabled khi app hiện chỉ cấu hình một Redis host, và tài nguyên riêng nào cần kiểm tra hoặc dọn sau lab AWS để tránh phí còn chạy.

**Trả lời:**

