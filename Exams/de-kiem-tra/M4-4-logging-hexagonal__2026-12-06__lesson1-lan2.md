# M4-4 · Đề Lesson 01 Logging

Chế độ TU_DUY_RONG. 8 câu × 5 điểm = 40 điểm, đạt từ 34/40. Có thể trả lời bằng lời hoặc pseudocode.

## Câu 1 - Từ code ra console (5đ)

Handler gọi log.info. Hãy xếp SLF4J, Logback, appender và encoder vào luồng, rồi nói bước nào quyết định mức INFO được ghi.

**Trả lời:**

## Câu 2 - Shipping vẫn in DEBUG (5đ)

Root INFO, com.shopcore.shipping DEBUG, Product không có override. Mỗi service gọi debug và info. Giả sử không có filter chặn thêm. Dòng nào hiện và vì sao?

**Trả lời:**

## Câu 3 - Chọn level theo tác động (5đ)

Product không tồn tại theo hợp đồng, một lần đọc giá retry rồi phục hồi, một lần hết retry nên trả 500. Chọn level nếu cần log cho từng case và giải thích.

**Trả lời:**

## Câu 4 - DEBUG tắt nhưng CPU tăng (5đ)

Ở ngưỡng INFO, app gọi log.debug với tham số buildExpensiveDetails() trong mỗi request. Hàm đó có chạy không, vì sao và tránh chi phí thế nào?

**Trả lời:**

## Câu 5 - Ba lớp ghi cùng một lỗi (5đ)

Adapter, Service và Advice đều ghi cùng một stack trace cho timeout. Chọn chỗ chịu trách nhiệm ghi và nói cần giữ thông tin nào khi chuyển lỗi lên, vì sao.

**Trả lời:**

## Câu 6 - Console đỏ nhưng HTTP 200 (5đ)

Service bắt timeout, gọi log.error rồi trả default. Controller trả 200. Giải thích hai kết quả và cách sửa khi hợp đồng yêu cầu 500.

**Trả lời:**

## Câu 7 - Log an toàn cho API AI (5đ)

Provider timeout. Có đề xuất ghi Authorization, cả prompt và response raw. Bạn chọn thông tin nào để ghi, bỏ thông tin nào, vì sao?

**Trả lời:**

## Câu 8 - Kiểm sau khi chỉnh (5đ)

Thiết kế phép kiểm local để xác nhận DEBUG chỉ bật cho shipping và một timeout chỉ có một stack trace. Nêu cả log và HTTP status cần thấy.

**Trả lời:**
