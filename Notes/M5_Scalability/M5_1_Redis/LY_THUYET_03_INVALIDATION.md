# Lesson 03 · Đổi giá Product thì xóa cache nào?

**Mục tiêu** · Lần được đường đi của bản giá mới sau update và phân biệt TTL với invalidation.

## Theo dõi Product 42

Ban đầu cả key chi tiết `products::42` và key danh sách `productLists::page0` chứa giá 250000. PUT đổi giá trong PostgreSQL thành 300000.

1. Ghi giá mới vào DB và đợi transaction commit thành công.
2. Invalidate key chi tiết **và** các danh sách có thể bị ảnh hưởng. Nếu chỉ xóa chi tiết, trang danh sách vẫn có thể hiện giá 250000.
3. Lần GET kế tiếp gặp miss, đọc giá mới từ DB và tạo bản cache mới.

TTL đặt hạn cho bản sao. Invalidation bỏ bản sao theo sự kiện ghi, nên app có thể thấy giá mới trước khi TTL cũ hết. Trong Spring, `@CacheEvict` mặc định chạy sau method thành công. Khi có transaction, cần phối hợp để invalidation diễn ra **sau commit**. DB và Redis vẫn có thể lệch tạm thời nếu thao tác xóa cache thất bại hoặc có request đọc song song. [Spring Cache annotations](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html) · [Bản chi tiết Lesson 03](LESSON_03_INVALIDATION_CONSISTENCY.md).

**Tự kiểm** · Nếu transaction rollback thì sao? → Giá DB vẫn cũ. Với invalidation được gắn đúng mốc after-commit, thao tác xóa cache của lần update này không chạy.

[Lesson 04 ngắn](LY_THUYET_04_DO_VA_XU_LY_LOI.md)
