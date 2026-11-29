# Kiểm chất lượng M3-5 Lesson 01 — 25/11/2026

Phạm vi: bài Lesson 01 viết lại, đề TU_DUY_RONG `lesson1-lan2`, đáp án/rubric và liên kết điều hướng liên quan. Đây là kiểm tài liệu, không phải kết quả chấm học viên hoặc xác nhận deliverable.

## Phạm vi và phiên bản

- Đọc AGENTS, prompt tạo đề hiện hành, phần roadmap M3-5, tiến độ, lesson/đề/rubric cũ, kế hoạch coverage và POM thực tế.
- Đúng module Java/Spring của chủ repo, không dùng bộ Python/FastAPI dành người khác.
- POM hiện khai báo Boot 4.1.1, Java 21, starter MVC; chưa có starter WebClient. Bài nói rõ dependency minh họa chưa được cài vào project.
- Bài giữ nhánh WebClient, không chuyển server sang WebFlux, không nâng framework theo tài liệu current. RestClient/Feign chỉ dùng để giải thích lựa chọn.
- Lesson 01 bao gồm bản chất timeout/error/side effect cần để hiểu client; triển khai retry/error mapping sâu và springdoc/Bearer/export vẫn ở Lesson 02–04.
- Bản lesson trước lần viết lại được giữ bằng file thêm `__TRUOC_2026_11_25`. Đề cũ và mọi bài làm/nhận xét cũ không bị thay.

## Kiểm bản chất

- Phân biệt hai HTTP request, role server/client, HTTP adapter với Repository local và DTO provider với DTO public.
- Contract giả lập có input, header, đơn vị, success body và nghĩa lỗi rõ; `.example` không được mô tả như dịch vụ gọi được.
- Mono của pipeline WebClient chưa subscribe không được coi đã lấy quote; không khẳng định mọi Mono đều lazy. Subscribe rồi trả success sớm là lỗi thứ tự.
- `.block(Duration)` giữ thread gọi trong luồng MVC; không gọi là nonblocking end-to-end, không đặt trên reactive event loop.
- Connect timeout không đồng nghĩa body/operation timeout; buffer là giới hạn gom body. Cancellation không chứng minh tác vụ remote đã bị hủy.
- Decode được JSON không thay validation response. Empty, thiếu amount, số tiền âm hoặc currency sai không trở thành success giả.
- Provider 401 do key backend không bị đánh đồng JWT frontend sai; status local là policy có error mapping, không phải mặc định của retrieve.
- URL/credential có trust boundary; CORS không chặn thay outbound backend; redirect bị hạn chế, TLS không trust-all.
- Transaction có thể giữ DB resources khi chờ remote; local rollback không hoàn tác payment remote. Chia transaction cũng cần xem concurrency/idempotency, không đưa ra lời hứa atomicity giả.
- Snippet minh họa đánh dấu response sai bằng IllegalStateException; bài ghi rõ chưa thay AppException/ErrorCode/handler thực tế hoặc hiện thực đầy đủ local policy.

## Nguồn chính thức được đối chiếu

Các link nằm gần nội dung tương ứng trong bài: Spring WebClient/synchronous use/configuration/retrieve; Spring Boot REST clients và customization; Reactor Mono API; JDK 21 HttpClient.Builder; Spring Cloud OpenFeign; OpenAPI Initiative; OWASP SSRF Prevention.

Tài liệu current được mở ngày 25/11/2026 có thể hiển thị phiên bản mới hơn project. Đây là nguồn kiểm cơ chế/API; không có kết luận project đã nâng phiên bản. Không đưa video chưa xem vào danh sách đã kiểm chứng.

## Kiểm snippet và cấu trúc

- Trích nguyên ba class hoàn chỉnh trong Markdown: CarrierConfiguration, CarrierQuote, CarrierClient.
- Biên dịch thành công bằng javac Java 21, `--release 21`, với Spring Framework 6.1.1, Reactor 3.6.0 và Reactive Streams 1.0.4 sẵn trong Maven cache. Không tải dependency hoặc thay POM để thực hiện check.
- Check này xác nhận cú pháp/type và các API dùng trong bộ cache nêu trên; **không xác nhận dependency resolution hay startup của BOM Boot 4.1.1**. Không trộn kết quả này với integration test.
- Các JSON block trong bài parse được; XML dependency fragment parse được; code fence cân bằng.
- Đề có đúng 8 câu, mỗi câu một ô Trả lời trống; đáp án có đúng 8 rubric, mỗi rubric cộng đủ 5 điểm. Tổng 40, đạt từ 34/40.
- Mọi câu có dữ kiện và mục bài học tương ứng. Không chấm thuộc tên API, không yêu cầu retry operator, cấu hình springdoc hoặc project hoàn chỉnh.
- Điều hướng README/LESSON_PLAN/QUY_TAC_CHAM trỏ bản mới, phân biệt với Lesson 02–04 và bản cũ. Các link nội bộ được kiểm tồn tại theo layout đích.

## Bảo toàn và đồng bộ

Nguồn sự thật: `/Users/lilnhan/Downloads/SOFTWARE_ENGINEER_LEARN`. Đồng bộ đúng các file thuộc lượt soạn sang `/Users/lilnhan/Documents/Learning_Vault/Software_Engineer`, theo mapping SE đang đăng ký; không ghi vào Vault cũ trong Downloads, không đồng bộ lại mảng AWS/AI/Classes ngoài phạm vi.

Giữ bản sao file đích trước khi thay, kiểm byte nguồn/Vault sau copy. Giữ nguyên hash `01_LO_TRINH.md`, `05_TIEN_DO.md` và `shopcore/pom.xml`; không đổi điểm, giờ học, con trỏ, trạng thái hoặc tick checklist. Những thay đổi đang có sẵn ở Security/JWT/OAuth2 và bộ Python không thuộc lượt này.

Chưa chạy ứng dụng shopcore, chưa gọi provider thật/stub, chưa kiểm serialization runtime, concurrency, timeout network thực tế hoặc merge deliverable. Khi thực hành sẽ kiểm các phần đó riêng.

## Điều chỉnh đề lần 3 theo yêu cầu tư duy rộng, không quá sâu

Giữ bài học và các đề lần 1/2. Thêm `M3-5-openapi-client__2026-11-25__lesson1-lan3.md` cùng đáp án/rubric riêng, cập nhật điều hướng tới bản này. Không tạo hoặc sửa bài làm/điểm người học.

Đề mới có 8 câu × 5 = 40đ, chỉ yêu cầu diễn giải luồng, trách nhiệm và quyết định cốt lõi. Bỏ yêu cầu phân tích Mono/subscription/thread, connect timeout so với thời gian block, buffer và operator. Câu 4 nói rõ endpoint trả kết quả cuối trong cùng response để không bắt đoán sync/job contract; câu 6 cung cấp rõ lỗi credential của backend; câu 8 cho timeline payment đủ để suy luận, không bắt tự thiết kế distributed transaction.

Rubric khớp từng vế; ghi rõ không bắt tên kỹ thuật hay code. Chấp nhận cách nói thông thường và cách đặt lớp hợp lý. Không hạ tiêu chuẩn đúng/sai về credential, dữ liệu giả thành công hoặc rollback remote, nhưng không thêm điểm trừ ẩn từ đề cũ. Coverage từng câu nằm cuối đáp án lần 3.

Đây chỉ là lượt đổi đề và điều hướng, không biên dịch/chạy lại snippet trong bài hoặc xác nhận runtime. Các kết quả biên dịch bên trên thuộc lượt soạn bài trước, không phải kiểm chứng mới của đề lần 3.
