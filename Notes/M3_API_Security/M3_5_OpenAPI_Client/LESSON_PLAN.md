# Kế hoạch M3-5

**Lesson 01 hiện hành:** bài viết lại ngày 25/11/2026 và [đề TU_DUY_RONG lần 3](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-25__lesson1-lan3.md). Đề lần 3 giảm độ sâu kỹ thuật theo yêu cầu trong phạm vi bài 1; không đổi trạng thái module.

Coverage đề lần 3: câu 1 luồng/hai HTTP boundary/Repository khi cần; câu 2 client/MVC/OpenAPI ở mức vai trò; câu 3 DTO/mapping giữ contract; câu 4 bắt đầu khác nhận kết quả cuối; câu 5 quản lý URL/credential; câu 6 response hợp lệ và lỗi credential backend; câu 7 chờ có giới hạn, không giả phí 0; câu 8 rollback local không tự hoàn tác side effect remote và tránh gọi lại mù quáng. Không kiểm operator, thread/buffer, từng lớp timeout, cấu hình retry hay springdoc. Các phần kỹ thuật chi tiết trong lesson vẫn để đọc/tra cứu.

**Lesson 02 hiện hành:** bài viết lại ngày 28/11/2026 và [đề tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson2-lan2.md). Câu 1 budget/số calls; câu 2 timeline retry/backoff; câu 3 lựa chọn lỗi; câu 4 quota/Retry-After; câu 5 mapping/boundary/bảo mật; câu 6 fallback; câu 7 payment/chống trùng; câu 8 kiểm chứng và quan sát. Tất cả được dạy trong bài mới, không kiểm operator, transport internals hoặc cách viết test.

**Lesson 03 hiện hành:** bài viết lại ngày 28/11/2026 và [đề tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson3-lan2.md). Coverage: 1 vai trò công cụ; 2 metadata→spec→UI→HTTP; 3 thông tin contract; 4 schema/example khác validation/default runtime; 5 hidden docs khác loại secret; 6 wrapper/paging; 7 error schema; 8 contract drift. Không kiểm syntax/version/dependency memorization, Bearer config hoặc export.

**Lesson 04 hiện hành:** bài viết lại ngày 29/11/2026 và [đề tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-29__lesson4-lan2.md). Coverage: 1 spec/runtime auth mismatch; 2 global security và login public; 3 UI Authorized nhưng 401; 4 docs visibility riêng API auth; 5 export HTML giả JSON; 6 docs JSON lộ dù UI chặn; 7 contract drift status; 8 checklist review trước khi gửi spec. Không bắt cú pháp annotations, command, JUnit hay policy production duy nhất. Đây là lesson cuối M3-5; không đổi trạng thái module.

| Checklist roadmap | Lesson | Câu kiểm tra |
| --- | --- | --- |
| WebClient hoặc OpenFeign, chọn và giải thích | 1 | 1–8 |
| Timeout, retry, error mapping | 2 | 1–8 |
| springdoc/OpenAPI3 annotations | 3 | 1–8 |
| Swagger UI + export openapi.json | 3/4 | Bài3 câu2; bài4 câu5,8 |
| Security scheme Bearer JWT và ranh giới runtime | 4 | Bài4 câu1–4,6,8 |

## Nối kiến thức đã học

- MVC: inbound JSON binding khác outbound response decoding; client HTTP không thay Repository.
- Config: base URL/credential từ config, không hard-code secret.
- JPA/PostgreSQL: không giữ transaction/connection DB trong lúc chờ external API nếu không cần; DB rollback không rollback remote side effect.
- REST: status upstream không nhất thiết bằng status local; DTO bảo vệ contract khỏi provider schema.
- JWT/Security: OpenAPI mô tả Bearer, SecurityFilterChain mới thực thi; Swagger UI không tự cấp token.

## Điều kiện chung của ví dụ

Local GET `/api/shipping/quote?postalCode=700000&weightGrams=500` gọi provider GET `/v1/quotes` cùng query. Provider dùng X-Api-Key riêng, không nhận JWT user của shopcore. Contract provider:200 trả amount/currency;404 nghĩa khu vực chưa hỗ trợ,401 nghĩa credential của shopcore sai. Đây là giả định bài học, không áp mọi provider ngoài đời.

Local policy: input 400; unsupported422; provider lỗi502; quá hạn 504; provider quota 429 được map 503. Không lấy số0 hoặc danh sách rỗng giả thành công khi dependency thất bại. Tổng deadline client operation không bao cả thời gian xử lý inbound MVC.

## Điều chưa được thực hiện

Deliverable roadmap vẫn là gọi một external API có error handling và expose UI/export trong shopcore. Tài liệu và đề không xác nhận đã merge/chạy. Không tạo project mới hoặc tick tiến độ. Khi thực hành phải chọn provider/stub thật, cấu hình credentials và kiểm network behavior.
