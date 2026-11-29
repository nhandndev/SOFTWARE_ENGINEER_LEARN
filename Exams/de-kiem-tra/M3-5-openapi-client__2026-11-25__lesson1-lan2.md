# M3-5 · Lesson 01 — External API Client · Đề mới lần 2

**Chế độ:** TU_DUY_RONG. **Phạm vi:** [Lesson 01 viết lại](../../Notes/M3_API_Security/M3_5_OpenAPI_Client/LESSON_01_WEBCLIENT_EXTERNAL_API_FLOW.md), không kiểm phần triển khai chi tiết của Lesson 02–04.

**8 câu × 5 điểm = 40 điểm.** Đạt từ **34/40 = 85%**; chuẩn hóa điểm thô / 40 × 100. Gợi ý 40–60 phút; thời gian không phải tiêu chí chấm. Đây là bản đề mới, không ghi đè đề hoặc bài làm cũ ngày 07/10/2026.

Được xem bài học và tài liệu. Viết ngắn bằng lời của bạn, nêu cơ chế và lý do. Không cần thuộc imports/operator/exception name, không phải xây project. Pseudocode được chấp nhận nếu đúng ý nghĩa. Không điền sẵn hoặc mở đáp án trước khi tự làm.

## Hợp đồng dùng chung

- `shopcore`: Boot 4.1.1, Java 21, server Spring MVC. Roadmap chọn WebClient cho nhánh gọi external API.
- Frontend gọi `GET /api/shipping/quote?postalCode=700000&weightGrams=500`, dùng Bearer token của shopcore.
- Input: postalCode đúng 6 chữ số, weightGrams từ 1 đến 30000. Giả sử Controller đã thực hiện validation đúng.
- Carrier giả định: `GET /v1/quotes` với cùng hai query, dùng X-Api-Key riêng của backend. Base URL do server cấu hình.
- Provider 200 hợp lệ: `{"amount":25000,"currency":"VND"}`; amount phải không âm và currency phải VND.
- Local 200: `{"fee":25000,"currency":"VND","provider":"demo-carrier"}`. Success không bọc thêm `data` trong đề này.
- Theo hợp đồng carrier, 404 nghĩa khu vực chưa hỗ trợ; 401 nghĩa API key backend sai. Policy shopcore: input sai 400; khu vực chưa hỗ trợ 422; response/provider lỗi 502; quá hạn 504. Không giả thành fee=0 khi call thất bại.

## Câu 1 — Có cần thêm Repository cho đủ ba tầng? (5 điểm)

Feature báo giá chỉ dùng postalCode, weightGrams và câu trả lời carrier; không đọc/ghi DB local. Một bạn thiết kế Controller → Service → `CarrierRepository`, trong đó Repository gọi HTTP sang hãng vận chuyển.

Hãy mô tả luồng bạn chọn từ frontend đến carrier rồi về frontend; chỉ ra hai HTTP request và vai trò của shopcore ở mỗi phía. Bạn có giữ CarrierRepository không, và khi nào một Repository local mới cần xuất hiện?

**Trả lời:**

## Câu 2 — Dùng WebClient có buộc chuyển MVC sang WebFlux? (5 điểm)

Nhóm đề nghị bỏ starter MVC và đổi toàn bộ Controller sang reactive, vì “WebClient là reactive nên server bắt buộc phải reactive”. Người khác đề nghị học thêm OpenFeign cùng lúc. Một bạn còn cho rằng chỉ cần viết OpenAPI là API sẽ tự gọi carrier.

Bạn giữ hoặc thay đổi những quyết định nào cho Lesson 01 này, và vì sao? Nêu vai trò của WebClient, OpenAPI và một lựa chọn client khác mà không biến câu trả lời thành danh sách thư viện cần cài.

**Trả lời:**

## Câu 3 — Provider đổi field, frontend có phải đổi theo? (5 điểm)

Ban đầu provider trả amount/currency, frontend dùng fee/currency/provider. Sau đó carrier đổi response thành `{"totalFee":25000,"currency":"VND"}` và xác nhận totalFee vẫn có cùng ý nghĩa/đơn vị với amount cũ.

Bạn đặt DTO và bước mapping ở đâu? Sửa phía nào để giữ contract frontend? Một bạn muốn trả nguyên JSON provider hoặc dùng luôn Product Entity làm DTO, bạn đánh giá thế nào? Vì sao tiền dùng BigDecimal trong bài?

**Trả lời:**

## Câu 4 — Đã tạo Mono thì đã lấy được báo giá chưa? (5 điểm)

Đoạn A chạy trong luồng MVC đồng bộ, chưa có subscription nào khác:

```java
Mono<CarrierQuote> pending = carrierClient.prepareQuote("700000", 500);
return "Đã có báo giá";
```

Đoạn B sửa thành:

```java
carrierClient.prepareQuote("700000", 500).subscribe();
return "Đã có báo giá";
```

Hai đoạn có bảo đảm lấy được báo giá trước khi trả response không? Cách chờ đồng bộ đã học là gì; thread nào vẫn chờ, và không nên block ở đâu?

**Trả lời:**

## Câu 5 — Forward JWT và nhận URL từ frontend có tiện hơn? (5 điểm)

Một bản thiết kế cho frontend truyền cả `providerUrl`. Backend dùng nguyên URL đó, copy Authorization/cookie inbound sang outbound và bật follow redirect. Lập luận là “đã có CORS nên không gọi được host lạ”.

Chỉ ra các rủi ro chính và cấu hình bạn chọn thay thế. Credential nào carrier cần theo hợp đồng bài? Không cần viết thuật toán allowlist hoặc cấu hình firewall.

**Trả lời:**

## Câu 6 — HTTP 200 có luôn là báo giá thành công? (5 điểm)

Client nhận các kết quả độc lập:

| Ca | Kết quả carrier |
|---|---|
| A | 200, body `{"amount":25000,"currency":"VND"}` |
| B | 200, body `{}`; giả sử decoder tạo CarrierQuote có hai field null |
| C | 200, không có body; pipeline hoàn tất rỗng |
| D | 401, API key backend sai |

Cho biết A có thể trở thành local success thế nào; B/C phải kiểm và xử lý theo hướng nào. Vì sao D không nên đơn giản trả 401 rồi yêu cầu frontend đăng nhập lại? Không cần thuộc tên exception hoặc tự viết handler hoàn chỉnh.

**Trả lời:**

## Câu 7 — Timeout nào đang giới hạn bước nào? (5 điểm)

Client cấu hình connect timeout 300 ms, buffer decode 64 KiB. Boundary MVC gọi `.block(Duration.ofMillis(1200))`. Một request thiết lập kết nối trong 100 ms, sau đó provider không gửi body trong 5 giây; chưa có response trước hạn chờ và không có retry.

Connect timeout có bắt được lần treo này không? Giới hạn 1200 ms giúp gì và có phải deadline toàn bộ inbound request không? Buffer 64 KiB giải quyết việc gì? Sau khi timeout, có thể kết luận provider chưa làm gì hoặc đã bị dừng chắc chắn không?

**Trả lời:**

## Câu 8 — DB rollback có hoàn tác payment remote? (5 điểm)

Trong một JPA transaction, Service đã đọc đơn từ DB rồi gọi payment. Provider thu tiền thành công nhưng response bị mất; backend timeout và rollback DB. Đồng đội đề nghị retry bằng một payment mới vì “rollback rồi nên chưa có gì xảy ra”.

Phân tích rủi ro tài nguyên DB khi chờ network, trạng thái có thể có của payment và nguy cơ retry. Đề xuất hướng kiểm soát ở mức thiết kế; không yêu cầu dựng Saga, code distributed transaction hoặc thuộc tên framework.

**Trả lời:**

---

Lưu bài sau khi điền rồi yêu cầu chấm **đúng file đề lần 2 này**. Bài chưa làm đủ chỉ có kết quả tạm; điểm kiến thức không tự xác nhận deliverable/module đã hoàn thành.
