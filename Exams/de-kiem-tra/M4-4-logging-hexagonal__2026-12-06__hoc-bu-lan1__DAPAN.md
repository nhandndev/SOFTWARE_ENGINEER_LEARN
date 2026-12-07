# M4-4 · Đáp án đề học bù

Mỗi câu 5 điểm. Chấm theo ý và chấp nhận cách giải thích tương đương.

## Câu 1 - Đi theo request

Controller nhận input (1), inbound port/use case (1), outbound port và adapter đọc giá (1), subtotal 500.000 (1), domain trả 0 (1).

## Câu 2 - Đổi Map sang JPA

Viết JPA adapter (1), cấu hình inject (1), giữ use case (1) và domain nếu contract giữ nguyên (1), adapter import port của application (1).

## Câu 3 - Hai kết quả đọc giá

Empty khi thiếu dữ liệu (1), use case báo không tìm thấy (1), HTTP 404 (1), không nuốt timeout thành empty (1), map lỗi kỹ thuật phù hợp, ví dụ 500/503 (1).

## Câu 4 - Đổi HTTP sang CLI

CLI là adapter vào (1), gọi inbound port/use case (1), thay phần đọc input và xuất output (1), giữ domain và lời gọi outbound port nếu yêu cầu giữ nguyên (2).

## Câu 5 - Tìm lỗi chậm trong JSON

Lọc số theo khoảng (1), durationMs thuộc từng event (1), requestId từ MDC (1), logger/encoder xuất console hoặc file (1), giải thích luồng tách khỏi HTTP response (1).

## Câu 6 - Mất ID

Filter cần bao quanh Security (2), worker cần truyền và cài context (2), cleanup trong finally (1).

## Câu 7 - Một lỗi nhiều stack trace

Chọn một ranh giới (1), tránh ghi trùng (1), giữ cause (1), metadata hữu ích như event/requestId (1), tránh ít nhất một loại bí mật/body nhạy cảm (1).

## Câu 8 - Xác nhận cả hai phần

Dùng port giả (1), ví dụ 250.000 × 2 (1), assert phí 0 (1), lấy ID từ response và đối chiếu JSON log (1), kiểm field và lỗi/status theo contract (1).
