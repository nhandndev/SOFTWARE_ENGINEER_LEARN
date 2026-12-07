# M4-4 · Đáp án và rubric Lesson 02

Mỗi câu 5 điểm. Cộng theo từng ý. Tổng tối đa 40 điểm.

## Câu 1 - Hai request xen nhau

Lọc requestId=A (1), header cung cấp mã cho client (1), Filter đặt key vào MDC trước chain (1), logger cùng thread lấy context (1), pattern in đúng key (1).

## Câu 2 - Thread được tái sử dụng

Exception bỏ qua cleanup thường (1), T1 tái sử dụng còn ID A (1), log B có thể mang ID cũ (1), dùng finally (1), remove đúng key hoặc restore giá trị cũ (1).

## Câu 3 - Header từ phía client

A dùng ID gửi lên (1), B sinh UUID mới (1), C sinh UUID mới (1), client có thể tự chọn hoặc tái sử dụng ID (1), xác thực dựa trên cơ chế xác thực của app (1).

## Câu 4 - Chỉ 401 thiếu ID

Security có thể ngắt chain (2), filter phía sau chưa chạy (1), chuyển filter gắn ID lên trước Security (1), kiểm lại log entry point bằng request bị từ chối (1).

## Câu 5 - Advice và ERROR dispatch

A vẫn có ID nếu log cùng thread (1), vì MDC còn trong scope chain (1), B có thể thiếu ID (1), do cleanup đã diễn ra hoặc dispatch khác (1), mẫu mặc định không gắn lại ở ERROR dispatch (1).

## Câu 6 - Worker thiếu ID

MDC theo thread (1), chụp context cần thiết khi giao task (1), lưu context cũ của worker (1), cài context trước khi chạy task (1), khôi phục hoặc dọn trong finally (1).

## Câu 7 - Header hiện còn log trống

Header và console là hai đầu ra riêng (1), MDC đã có key nên kiểm Logback pattern (1), dùng %X{requestId} hoặc cấu hình tương đương (2), chọn đúng key và appender đang hoạt động (1).

## Câu 8 - Tự kiểm cleanup

A trong chain có demo_A (1), response header được set trước khi gọi chain (1), sau A key bị remove hoặc restore (1), B nhận ID mới (1), sau B cũng dọn và giữ nguyên key không thuộc filter (1).
