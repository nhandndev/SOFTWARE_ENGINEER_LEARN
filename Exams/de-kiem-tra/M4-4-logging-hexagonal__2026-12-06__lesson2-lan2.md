# M4-4 · Đề Lesson 02 Request ID và MDC

Chế độ TU_DUY_RONG. 8 câu × 5 điểm = 40 điểm, đạt từ 34/40. Trả lời bằng lời hoặc pseudocode. Dùng hành vi của Filter trong bài làm giả định chung.

## Câu 1 - Hai request xen nhau (5đ)

A trả 500 và response có X-Request-ID A. Console xen các dòng A và B. Bạn lọc theo gì? Filter và logging pattern góp phần thế nào?

**Trả lời:**

## Câu 2 - Thread được tái sử dụng (5đ)

A dùng T1 và ném exception. Cleanup đặt sau chain.doFilter. Điều gì xảy ra với B trên T1 nếu B ghi log trước khi đặt ID mới? Sửa thế nào và giữ key khác ra sao?

**Trả lời:**

## Câu 3 - Header từ phía client (5đ)

Theo mẫu, A gửi một ID hợp lệ, B gửi hai giá trị và C không gửi header. Chọn ID cho từng case và nói vì sao ID hợp lệ không dùng để xác thực.

**Trả lời:**

## Câu 4 - Chỉ 401 thiếu ID (5đ)

Log 200 có ID. Security trả 401 và log ở entry point thiếu ID. Filter đang đặt sau Security. Giải thích và chọn thay đổi.

**Trả lời:**

## Câu 5 - Advice và ERROR dispatch (5đ)

Tình huống A là lỗi được Advice xử lý đồng bộ bên trong chain. B là container tạo ERROR dispatch sau khi filter đã thoát. So sánh khả năng thấy ID và lý do.

**Trả lời:**

## Câu 6 - Worker thiếu ID (5đ)

Service có ID trước khi submit task. Log của worker thiếu ID. Mô tả các bước để worker có context đúng và tự dọn.

**Trả lời:**

## Câu 7 - Header hiện còn log trống (5đ)

Postman nhận X-Request-ID, Service chạy đồng bộ và MDC.get trả đúng ID, nhưng console chỉ có level và message. Bạn kiểm gì và sửa ở đâu?

**Trả lời:**

## Câu 8 - Tự kiểm cleanup (5đ)

Lập phép kiểm với A gửi demo_A rồi ném exception, B không gửi header và chạy trên cùng thread. Kiểm log, header khi có thể và MDC sau từng lần xử lý.

**Trả lời:**
