# Lesson 02 · Một request Spring Boot qua cache thế nào?

**Mục tiêu** · Chỉ được lúc nào Service chạy, lúc nào DB chạy, và vì sao hai request có thể dùng chung hoặc phải dùng key riêng.

## Trace hai lượt GET

Giả sử Controller gọi method Service do Spring quản lý. Method có `@Cacheable` và dùng Redis làm kho cache.

```text
GET lần 1 → Spring tìm key → MISS → chạy method → đọc DB
          → Redis lưu kết quả kèm TTL → trả kết quả

GET lần 2 → Spring tìm cùng key → HIT → trả kết quả từ Redis
```

**Spring cache proxy** là phần chặn lời gọi Service để kiểm key trước khi chạy method. Khi hit, body method được bỏ qua. Trong cơ chế proxy mặc định, gọi `this.list()` bên trong chính Service không đi qua lớp chặn này. [Spring Cache annotations](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html).

## Key phải đại diện đúng kết quả

- `GET /products?page=0&size=20` và `GET /products?page=1&size=20` khác trang. Nếu dùng chung key, trang 1 có thể nhận kết quả trang 0.
- Hãy đưa các yếu tố làm đổi kết quả vào key. Ví dụ page, size, filter và sort. Dùng cùng quy tắc chuẩn hóa cho key và query.
- Cache **DTO kết quả** gồm danh sách và metadata cần thiết. Tạo DTO trước khi rời phần đọc dữ liệu để việc đọc từ Redis có đủ thông tin trả response, kể cả khi dữ liệu JPA gốc có quan hệ lazy.

**Tự kiểm** · Hai GET cùng URL đều trả 200. Làm sao biết lần hai hit cache? → Kiểm log hoặc bộ đếm tại method đọc nguồn. Nếu key còn và lần hai không chạy method, bạn có bằng chứng rõ hơn việc chỉ nhìn HTTP status.

[Bản chi tiết Lesson 02](LESSON_02_CACHE_ASIDE_SPRING_CACHE.md) · [Demo Spring Boot](THUC_HANH_SPRING_BOOT.md) · [Lesson 03 ngắn](LY_THUYET_03_INVALIDATION.md)
