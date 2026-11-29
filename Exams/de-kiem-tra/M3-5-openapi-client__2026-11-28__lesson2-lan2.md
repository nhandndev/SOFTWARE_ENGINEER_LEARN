# M3-5 · Lesson 02 — Timeout, retry và xử lý lỗi · Tư duy rộng

**8 câu × 5 điểm = 40 điểm; đạt kiến thức từ 34/40 = 85%.** Thời gian gợi ý 35–50 phút, không phải tiêu chí chấm.

Bài học: [Lesson 02 viết lại 28/11/2026](../../Notes/M3_API_Security/M3_5_OpenAPI_Client/LESSON_02_TIMEOUT_RETRY_ERROR_MAPPING.md).

Trả lời bằng lời, được tra bài. Không cần viết code, thuộc operator, tên exception, cách cài retry hoặc công thức jitter. Đề kiểm cách giải thích và quyết định; không yêu cầu dựng app/circuit breaker/Saga. Chưa mở đáp án nếu muốn tự làm.

## Hợp đồng chung để không phải đoán

- Shopcore dùng GET hỏi báo giá hãng; thao tác chỉ đọc, không tạo đơn/thu tiền.
- Quote hợp lệ có amount không âm và currency VND; thiếu quote không có nghĩa miễn phí.
- Mỗi attempt tối đa 800 ms, retry tối đa **1 lần**, nghỉ 100 ms, tổng operation client tối đa 1800 ms. Những giá trị là ví dụ, không cần học thuộc.
- Policy: lỗi 502/503/504 hoặc timeout một attempt GET có thể retry khi còn lượt/budget. Không tự retry 404 unsupported, 401 key backend sai, 429 quota, response sai contract hoặc network error chưa phân loại.
- Sau khi xử lý policy: unsupported là business result; lỗi provider/response là lỗi tích hợp; hết budget là timeout. Không bắt nhớ số status local cụ thể.
- Các câu độc lập, giả định không có retry ở tầng khác trừ khi được nói rõ.

## Câu 1 — Mỗi lần có timeout rồi thì đã đủ chưa? (5đ)

Một bạn giới hạn mỗi lần gọi 800 ms nhưng cho retry mãi vì “mỗi lần đều có timeout nên không thể chờ vô hạn”.

1. Cách nghĩ đó thiếu gì? Vì sao cần cả giới hạn số lần và thời gian cho toàn operation?
2. Theo hợp đồng chung, “retry tối đa 1 lần” là tối đa bao nhiêu lần gọi hãng? Giới hạn operation client có tự bao cả validation/DB/serialization của request frontend không?

**Trả lời:**

## Câu 2 — Lần đầu lỗi, lần sau có kết quả (5đ)

Hãng trả 503 sau 300 ms ở lần đầu. Backend nghỉ 100 ms rồi gọi lại, lần 2 nhận quote hợp lệ sau 400 ms. Tổng budget còn đủ, không có lỗi khác.

1. Frontend cuối cùng nên nhận báo giá thành công hay lỗi 503 của lần đầu? Vì sao?
2. Có bao nhiêu lần gọi hãng? Khoảng nghỉ trước retry giúp gì? Nếu lần thứ hai cũng 503 thì có tự gọi lần thứ ba không?

**Trả lời:**

## Câu 3 — Có lỗi là thử lại hết? (5đ)

Xét ba trường hợp độc lập: A — 404 khu vực không hỗ trợ; B — 401 API key backend sai; C — 200 nhưng amount âm.

Với từng trường hợp, em có tự retry theo policy bài không, và vì sao? Một bạn định retry tất cả vì “gọi lại biết đâu hết lỗi”; giải thích vấn đề chung của đề nghị này.

**Trả lời:**

## Câu 4 — Hãng giới hạn quota (5đ)

Hãng trả 429, gợi ý đợi 30 giây bằng Retry-After. Operation hiện tại chỉ có budget tối đa 1,8 giây. Đồng đội muốn gọi lại ngay liên tục; người khác muốn giữ request chờ đủ 30 giây.

Em chọn cách phản ứng nào cho request hiện tại? Giải thích vì sao hai đề nghị trên không phù hợp policy/budget, và frontend cần được thông báo theo hướng nào. Không cần thiết kế queue hoặc thuộc mã HTTP local.

**Trả lời:**

## Câu 5 — Dịch lỗi về API của mình (5đ)

Client phát hiện key shopcore gửi hãng sai, hoặc việc hỏi hãng đã hết thời gian. Service chạy trong luồng MVC bình thường. Provider error body còn chứa thông tin nội bộ.

1. Nêu trách nhiệm chung của client/adapter, Service và handler MVC khi đưa lỗi về frontend. Có cần biến mọi lỗi thành AppException business không?
2. Có nên chuyển nguyên provider body/stack trace ra ngoài hoặc yêu cầu user login lại vì key backend sai không? Frontend nên nhận kiểu thông tin gì?

**Trả lời:**

## Câu 6 — Không có quote thì trả dữ liệu nào? (5đ)

Hãng không cung cấp quote. Backend định trả phí 0 để giao diện khỏi báo lỗi. Sau đó có đề nghị dùng quote đã lưu từ hôm qua, dù contract hiện chưa nói về quote cũ.

Vì sao phí 0 không phải fallback hợp lệ ở đây? Nếu business muốn cho dùng quote cũ thì cần thống nhất/kiểm những điều gì trước? Có bắt buộc mọi lỗi đều phải có fallback không?

**Trả lời:**

## Câu 7 — Payment không được retry như báo giá (5đ)

Provider đã thu tiền nhưng response bị mất. Shopcore timeout và chưa biết kết quả. Provider có tài liệu chống trùng cho **cùng mã tác vụ và cùng nội dung** trong phạm vi hợp đồng; backend có thể tra cứu trạng thái giao dịch.

1. Có được kết luận chưa thu tiền rồi tạo giao dịch/key mới ngay không? Vì sao?
2. Em dùng việc tra cứu hoặc cơ chế chống trùng thế nào cho cùng ý định thanh toán? Nếu provider không hỗ trợ chống trùng, tự thêm header có làm thao tác an toàn không?

Không cần gọi đúng tên idempotency hoặc xây transaction phân tán.

**Trả lời:**

## Câu 8 — Kiểm và ghi log những gì? (5đ)

Em chưa cần viết test, chỉ lập kế hoạch. Chọn **hai** ca trong: 503 rồi 200 hợp lệ; 404 unsupported; provider treo không phản hồi.

1. Với mỗi ca, nêu số lần gọi/kết quả hoặc giới hạn chờ mong đợi để biết policy chạy đúng.
2. Nêu hai thông tin hữu ích để theo dõi call khi có lỗi, và một loại dữ liệu không nên log. Mock chỉ trả object có chứng minh socket/HTTP client thật đã hoạt động đúng không?

**Trả lời:**

---

Lưu bài rồi nhờ chấm đúng file này. Chưa làm đủ thì chỉ có điểm tạm. Điểm lesson không tự xác nhận deliverable hoặc hoàn tất M3-5; đề cũ vẫn được giữ riêng.
