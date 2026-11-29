# M3-5 · Lesson 01 — Hiểu cách backend gọi API bên ngoài

**Chế độ:** TU_DUY_RONG · **Bản mới lần 3:** giảm độ sâu kỹ thuật theo yêu cầu ngày 25/11/2026.

**8 câu × 5 điểm = 40 điểm. Đạt kiến thức từ 34/40 = 85%.** Thời gian gợi ý 30–45 phút, không phải tiêu chí chấm.

Bài học: [Lesson 01 — External API Client](../../Notes/M3_API_Security/M3_5_OpenAPI_Client/LESSON_01_WEBCLIENT_EXTERNAL_API_FLOW.md).

## Làm bài thế nào?

- Trả lời bằng lời của bạn, ngắn nhưng có lý do. Được nhìn bài học/tra tài liệu, chưa mở đáp án.
- Chỉ cần nắm luồng, trách nhiệm, dữ liệu, quyền và cách phản ứng khi lỗi. **Không cần viết code, thuộc tên exception, operator Reactor, thread/scheduler hoặc cấu hình timeout chi tiết.**
- Các câu độc lập theo dữ kiện đã cho. Câu nào cũng được nêu cách khác nếu đáp ứng đúng yêu cầu và giải thích được.
- Đây là đề Lesson 01; chưa yêu cầu cấu hình springdoc, retry/backoff, OAuth2 hoặc xây project.

## Bối cảnh chung

`shopcore` là backend Spring MVC. Frontend xin phí giao hàng:

```http
GET /api/shipping/quote?postalCode=700000&weightGrams=500
Authorization: Bearer <token của shopcore>
```

Hãng vận chuyển cung cấp một API giả định. Backend gọi hãng bằng **API key riêng do server giữ**. Trong đề này:

- Input đã hợp lệ và người dùng được phép hỏi báo giá, trừ khi câu nói khác.
- Hãng trả báo giá hợp lệ: `{"amount":25000,"currency":"VND"}`.
- Frontend được hứa nhận: `{"fee":25000,"currency":"VND"}`.
- Báo giá cần có số tiền không âm và đúng tiền tệ VND. Không có dữ liệu không được tự hiểu là miễn phí.
- API hãng chỉ là hợp đồng minh họa; không cần gọi thật.

## Câu 1 — Backend có phải lúc nào cũng chỉ nhận request? (5 điểm)

Frontend gọi shopcore; shopcore phải hỏi hãng vận chuyển mới biết phí. Feature này chưa cần đọc hoặc ghi DB.

1. Kể luồng chính từ frontend đến hãng rồi trả kết quả về frontend. Nêu vai trò của Controller, Service và phần gọi HTTP ra hãng.
2. Có mấy cuộc gọi HTTP giữa các hệ thống trong luồng trên? Shopcore làm server hay client ở từng cuộc gọi?
3. Có bắt buộc thêm Repository/DB cho đủ ba lớp trong feature này không? Vì sao?

**Trả lời:**

## Câu 2 — WebClient và OpenAPI có cùng nhiệm vụ không? (5 điểm)

Một bạn nói: “Viết tài liệu OpenAPI xong thì backend sẽ tự gọi API hãng, không cần HTTP client.” Bạn khác nói: “Dùng WebClient thì phải viết lại toàn bộ server MVC.”

1. WebClient làm việc gì, OpenAPI làm việc gì?
2. Em có đồng ý với hai nhận định trên không? Giải thích ngắn; không cần kể tên thư viện thay thế.

**Trả lời:**

## Câu 3 — Hãng đổi JSON thì giao diện có phải sửa không? (5 điểm)

Hãng đổi field `amount` thành `totalFee`, vẫn cùng đơn vị và ý nghĩa. Giao diện vẫn đang dùng field `fee` như hợp đồng chung.

1. Em sẽ sửa phần tích hợp/mapping phía backend thế nào để giữ response cho frontend?
2. Vì sao nên tách object nhận từ hãng và object trả cho frontend, thay vì trả nguyên JSON hãng?

Chỉ cần nói trách nhiệm và ý nghĩa DTO; không cần viết class hoặc chọn một tên lớp duy nhất.

**Trả lời:**

## Câu 4 — Đã gửi yêu cầu đi có nghĩa đã thành công chưa? (5 điểm)

API local được thiết kế trả **báo giá cuối cùng trong cùng response**, không phải API tạo job. Backend vừa bắt đầu hỏi hãng, chưa có kết quả, nhưng Controller trả ngay `200` và báo “đã lấy được phí 25000”. Con số này chưa được hãng xác nhận.

1. Cách trả trên sai ở đâu?
2. Trong thiết kế đã cho, backend nên chờ/kiểm điều gì trước khi trả thành công? Nếu không nhận được kết quả trong khoảng chờ cho phép thì nên thông báo theo hướng nào?

Không cần giải thích Mono, subscribe hoặc viết cách chờ bằng code.

**Trả lời:**

## Câu 5 — Dùng token của ai, gọi đến đâu? (5 điểm)

Theo hợp đồng chung, hãng chỉ nhận API key của shopcore. Đồng đội đề nghị frontend gửi thêm `providerUrl`, backend gọi nguyên URL đó và chuyển luôn Bearer token của người dùng sang hãng cho tiện.

1. Em sẽ lấy địa chỉ API hãng và API key từ phía nào? Frontend cần gửi những dữ liệu gì của bài toán báo giá?
2. Vì sao không nên nhận mọi URL tùy ý hoặc forward token người dùng sang bên ngoài trong thiết kế này?

Không cần thuộc tên SSRF hoặc viết thuật toán kiểm URL.

**Trả lời:**

## Câu 6 — Nhận được response vẫn phải xem nó có nghĩa gì (5 điểm)

Xét hai trường hợp độc lập:

| Trường hợp | Hãng trả về |
|---|---|
| A | HTTP 200 nhưng thiếu amount hoặc amount âm, không đạt contract báo giá |
| B | HTTP 401; hãng xác nhận API key của backend không hợp lệ, token frontend vẫn hợp lệ |

1. Với A, em có trả phí 0 và báo thành công không? Backend nên làm gì với kết quả đó?
2. Với B, có nên yêu cầu người dùng đăng nhập lại shopcore không? Lỗi nằm ở quan hệ nào và cần xử lý theo hướng nào?

Không bắt nhớ mã HTTP local cụ thể; phải phân biệt được success thật với lỗi dữ liệu/lỗi tích hợp.

**Trả lời:**

## Câu 7 — Hãng chậm hoặc không trả lời (5 điểm)

Một API luôn chờ hãng vô thời hạn. Khi hãng không phản hồi, nhiều request frontend cùng bị treo. Một bạn đề nghị: “Cứ trả 0 đồng cho người dùng khỏi thấy lỗi.”

1. Vì sao backend cần giới hạn thời gian chờ?
2. Khi quá hạn, nên trả kết quả theo hướng nào? Vì sao trả phí 0 giả thành công lại không đúng?

Không yêu cầu phân biệt các loại timeout, buffer hay viết số mili giây.

**Trả lời:**

## Câu 8 — Timeout có chứng minh bên kia chưa làm gì không? (5 điểm)

Đổi ví dụ sang một API thanh toán. Provider **đã thu tiền**, nhưng response bị mất trên đường về. Shopcore timeout rồi rollback DB local. Đồng đội nói: “DB rollback rồi nên phía payment chắc cũng chưa thu; cứ gửi một lần thu tiền mới.”

1. Nhận định đó đúng hay sai? Rollback DB local có tự hoàn tác hành động của provider không?
2. Trước khi gửi lại một lần thu tiền, em muốn kiểm tra/xác nhận hoặc có cơ chế gì để tránh thu hai lần?

Chỉ cần nêu được nguy cơ và hướng xử lý có lý do. Không cần dựng Saga, distributed transaction hoặc nhớ tên kỹ thuật chống trùng.

**Trả lời:**

---

Lưu bài trước khi nhờ chấm. Điểm chỉ xác nhận kiến thức Lesson 01; không tự chứng minh đã thực hành hoặc hoàn tất cả module. Đề lần 1/2 vẫn được giữ; chấm bản này theo rubric **lần 3**.
