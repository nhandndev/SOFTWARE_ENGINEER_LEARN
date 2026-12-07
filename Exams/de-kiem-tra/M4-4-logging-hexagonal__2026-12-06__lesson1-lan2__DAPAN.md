# M4-4 · Đáp án và rubric Lesson 01 Logging

Mỗi câu 5 điểm. Chấm từng ý. Tổng 40 điểm.

## Câu 1 - Từ code ra console

SLF4J nhận lời gọi API (1), Logback kiểm mức logger (1), lời gọi hợp lệ tạo event (1), appender chuyển event ra đích (1), encoder định dạng nội dung (1).

## Câu 2 - Shipping vẫn in DEBUG

Shipping hiện DEBUG và INFO (2), Product chỉ INFO (2), giải thích kế thừa từ logger cha gần nhất được cấu hình (1).

## Câu 3 - Chọn level theo tác động

404 dự kiến có thể bỏ log riêng hoặc DEBUG (1), retry phục hồi có thể WARN (1), thao tác thất bại có thể ERROR (1), giải thích theo tác động và khả năng phục hồi (2). Chấp nhận chính sách hợp lý khác.

## Câu 4 - DEBUG tắt nhưng CPU tăng

Vẫn chạy (1), Java tính tham số trước lời gọi (2), đặt bên trong isDebugEnabled hoặc dùng cách trì hoãn phù hợp (2).

## Câu 5 - Ba lớp ghi cùng một lỗi

Chọn một điểm, ví dụ Advice (2), bỏ log trùng ở lớp chuyển tiếp (1), giữ exception gốc hoặc cause (1), bảo toàn vị trí và nguyên nhân để điều tra (1).

## Câu 6 - Console đỏ nhưng HTTP 200

ERROR chỉ là event (1), Service đã chuyển lỗi thành default (1), Controller tạo 200 (1), chuyển exception đến điểm xử lý đúng (1), điểm đó dựng 500 theo contract (1).

## Câu 7 - Log an toàn cho API AI

Loại header/token (1), tránh prompt/response raw (1), đề xuất metadata như event, thời lượng, outcome (2), giải thích vì sao vẫn tra được lỗi hoặc giảm rủi ro rò rỉ (1).

## Câu 8 - Kiểm sau khi chỉnh

Chạy shipping và một package đối chứng (1), DEBUG đúng phạm vi (1), mô phỏng một timeout (1), đúng một stack trace ở ranh giới đã chọn (1), status đúng hợp đồng (1).
