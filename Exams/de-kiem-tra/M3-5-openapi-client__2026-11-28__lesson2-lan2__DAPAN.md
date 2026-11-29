# Đáp án và rubric · M3-5 Lesson 02 · Tư duy rộng lần 2

Chấm [đề ngày 28/11/2026](M3-5-openapi-client__2026-11-28__lesson2-lan2.md): 8 câu × 5 = 40đ; đạt từ 34/40; điểm % = thô/40 × 100. Chấm theo ý nghĩa, không yêu cầu code/operator/exception names hoặc thuộc số status. Đề chưa hoàn tất chỉ có điểm tạm.

Không dùng các vế kỹ thuật của đề lần 1 làm tiêu chí ẩn. Giải thích ngắn có lý do được tính; không tự bù ý người học chưa viết, không bắt một cách đặt class/mapping duy nhất.

## Câu 1 — Giới hạn từng lần và tổng (5đ)

**Đáp án đủ:** Một attempt có giới hạn nhưng retry vô hạn vẫn có thể kéo dài toàn operation và tăng tải/quota. Cần giới hạn số lần và tổng thời gian, bao cả khoảng nghỉ; hết budget thì dừng. Retry 1 lần là tối đa 2 calls. Budget client không tự bao validation/DB/serialization trước/sau call của inbound request.

| Ý | Điểm |
|---|---|
| Thấy per-attempt timeout không chặn được operation retry mãi, nêu hậu quả | 2 |
| Cần giới hạn tổng và số lượt, hết budget dừng | 1 |
| Retry 1 là tối đa 2 calls | 1 |
| Phân biệt operation client với toàn request frontend | 1 |

Không bắt cộng mili giây, kể tên timeout transport hoặc chứng minh scheduler.

## Câu 2 — Kết quả cuối và backoff (5đ)

**Đáp án đủ:** Frontend nhận success từ quote lần 2 hợp lệ, vì policy cho thử lại và budget đủ; không bắt trả 503 lần đầu như kết quả cuối. Tổng 2 call hãng. Khoảng nghỉ giúp tránh dồn tải khi hãng đang lỗi. Nếu lần 2 vẫn 503 thì hết lượt, dừng và báo lỗi provider, không call lần 3.

| Ý | Điểm |
|---|---|
| Trả success từ quote lần 2, có lý do theo policy/kết quả hợp lệ | 2 |
| Nêu 2 call hãng | 1 |
| Hiểu khoảng nghỉ giảm retry dồn dập | 1 |
| Lần 2 lỗi thì dừng, không tự call lần 3 | 1 |

Không bắt tính 800 ms hoặc giải thích jitter nếu không được hỏi.

## Câu 3 — Chọn lỗi, không retry mọi thứ (5đ)

**Đáp án đủ:** A không retry vì khu vực không hỗ trợ là business result theo contract. B không retry, phải kiểm key/config của tích hợp. C không retry tự động vì response sai contract, không có cơ sở coi là lỗi tạm. Retry tất cả không sửa đúng nguyên nhân, còn thêm tải/thời gian/quota/chi phí; chỉ chọn lỗi phù hợp và thao tác an toàn.

| Ý | Điểm |
|---|---|
| A không retry và đúng lý do | 1 |
| B không retry và đúng lý do | 1 |
| C không tự retry và đúng lý do | 1 |
| Phản biện retry tất cả: không sửa nguyên nhân + tăng tải/thời gian/quota | 2 |

Không trừ vì không nhớ tên nhóm lỗi nội bộ.

## Câu 4 — Quota và ngân sách (5đ)

**Đáp án đủ:** Không gọi dồn ngay khi bị quota; không giữ request hiện tại chờ 30 giây vượt budget 1,8 giây. Dừng operation theo policy và trả thông báo feature tạm không lấy được quote/do dependency chưa khả dụng. Có thể xử lý quota hoặc lên lịch/thử lại sau theo thiết kế khác, nhưng chưa cần dựng nó trong câu trả lời. Không đổ lỗi token user hoặc giả quote.

| Ý | Điểm |
|---|---|
| Nhận ra 429 là giới hạn/quota của hãng | 1 |
| Không retry ngay liên tục vì làm thêm tải/quota | 1 |
| Không chờ 30 giây trong operation có budget 1,8 giây | 1 |
| Dừng và phản hồi tạm không có kết quả/tạm không khả dụng rõ, không giả success | 2 |

Không bắt local 503, Retry-After forwarding hay queue.

## Câu 5 — Boundary và lỗi an toàn (5đ)

**Đáp án đủ:** Client/adapter phân loại kết quả/lỗi hãng; Service xử lý ý nghĩa business nếu có; handler MVC chuyển exception phù hợp thành status/body local. Không phải mọi lỗi kỹ thuật đều là AppException business. Frontend nhận code/message an toàn theo contract. Không trả raw body/stack trace/secret; key backend sai không phải lý do bắt user login lại.

| Ý | Điểm |
|---|---|
| Phân biệt hợp lý client, Service và handler MVC | 2 |
| Không ép mọi lỗi kỹ thuật thành business AppException | 1 |
| Response an toàn, không raw internal body/stack trace/secret | 1 |
| Key backend sai cần sửa tích hợp, không yêu cầu user login lại | 1 |

Cách mapping khác vẫn được nếu giải thích đúng boundary/contract. Không bắt thuộc annotation Advice hoặc tên exception.

## Câu 6 — Fallback phải có nghĩa business (5đ)

**Đáp án đủ:** Không có quote không đồng nghĩa miễn phí, nên phí 0 là success giả. Muốn dùng quote cũ phải có policy cho phép, đúng trường hợp/đơn vị/điều kiện và đủ mới; cho client biết dữ liệu từ cache/stale/thời điểm theo contract để không hiểu là quote mới. Không bắt buộc có fallback: báo tạm không lấy được dữ liệu có thể đúng hơn.

| Ý | Điểm |
|---|---|
| Phí 0 có ý nghĩa khác với không có kết quả, không được bịa success | 2 |
| Quote cũ cần policy và kiểm đúng trường hợp/độ mới/điều kiện | 1 |
| Minh bạch nguồn/thời điểm/stale theo hợp đồng | 1 |
| Fallback không bắt buộc, có thể trả lỗi trung thực | 1 |

Không bắt thiết kế cache hoặc liệt kê mọi metadata có thể có.

## Câu 7 — Retry payment và chống trùng (5đ)

**Đáp án đủ:** Không kết luận chưa thu từ timeout; theo dữ kiện đã thu, tạo key/giao dịch mới có thể thu lần hai. Tra trạng thái theo mã giao dịch hoặc dùng lại mã của cùng ý định/nội dung theo hợp đồng chống trùng provider. Không đổi key cho một retry của cùng tác vụ. Provider không hỗ trợ thì thêm header tùy ý không tạo guarantee; phải xác minh/đối soát thay vì retry mù quáng.

| Ý | Điểm |
|---|---|
| Timeout không chứng minh chưa thu, nhận ra nguy cơ thu hai lần | 2 |
| Hướng tra cứu hoặc dùng cơ chế chống trùng provider có hợp đồng | 1 |
| Cùng tác vụ/nội dung dùng mã thích hợp cũ theo contract, không tạo key mới vô cớ | 1 |
| Tự thêm header không khiến provider tự bảo đảm chống trùng | 1 |

Không bắt tên idempotency, Saga, compensation hoặc xử lý mọi race condition.

## Câu 8 — Mong đợi và quan sát (5đ)

**Đáp án đủ:** Chọn hai ca và nêu kết quả tương ứng: 503→200 có 2 calls, success; 404 có 1 call, business unsupported; treo thì kết thúc theo giới hạn chờ/số lần đã cấu hình, không vô hạn (số call cụ thể tùy budget và timeout đã nêu). Theo dõi ví dụ latency, attempts, loại lỗi, request/correlation ID; không log secret/token/PII không cần. Mock chỉ trả object không chứng minh socket/HTTP transport thật, cần kiểm tích hợp với stub HTTP/client thật khi thực hành.

| Ý | Điểm |
|---|---|
| Ca thứ nhất đúng số call/kết quả hoặc giới hạn chờ theo dữ kiện | 1.5 |
| Ca thứ hai đúng số call/kết quả hoặc giới hạn chờ theo dữ kiện | 1.5 |
| Hai thông tin quan sát có ích và một loại dữ liệu không nên log | 1 |
| Hiểu giới hạn mock object so với HTTP/transport thật | 1 |

Trong 1đ quan sát/bảo mật: mỗi thông tin quan sát phù hợp được 0,25đ (tối đa 0,5đ), nêu một loại dữ liệu không nên log được 0,5đ. Không đòi tool/metric name cố định. Không bắt viết JUnit hay cài stub server.

## Coverage với bài học

| Câu | Mục Lesson 02 | Năng lực |
|---|---|---|
| 1 | 3 | Phân biệt giới hạn từng lần/tổng và số call |
| 2 | 4–5 | Trace retry, backoff và kết quả cuối |
| 3 | 2, 4 | Chọn lỗi retry theo nguyên nhân |
| 4 | 4.4 | Quota và Retry-After trong budget |
| 5 | 6 | Error mapping, trách nhiệm, không lộ lỗi nội bộ |
| 6 | 8 | Fallback có contract, không giả dữ liệu |
| 7 | 9 | Payment side effect và chống trùng đúng hợp đồng |
| 8 | 10–11 | Mong đợi kiểm chứng và quan sát an toàn |

Tám rubric × 5 = 40đ. Không tự chuyển module sang đạt chỉ vì lesson đạt hoặc người học nói đã đọc; code/deliverable vẫn cần bằng chứng riêng.
