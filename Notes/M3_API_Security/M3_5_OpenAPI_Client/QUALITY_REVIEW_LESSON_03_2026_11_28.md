# Kiểm chất lượng M3-5 Lesson 03 · 28/11/2026

## Phạm vi và bảo toàn

Viết lại Lesson 03 OpenAPI/springdoc theo hướng tư duy rộng, có ví dụ và giải thích luồng. Giữ bản trước tại `LESSON_03_OPENAPI_SPRINGDOC_CONTRACT__TRUOC_2026_11_28.md`; tạo đề/đáp án `2026-11-28__lesson3-lan2`, giữ đề/bài làm cũ. Chỉ cập nhật điều hướng README/plan/quy tắc chấm, không đổi 01/05/POM hoặc Lesson 04.

Xác nhận module có 4 lesson; Lesson 03 chưa phải cuối, Lesson 04 về Bearer/export/verification vẫn còn nguyên. Không tự coi việc soạn sẵn là người học đã mở/học/đạt module.

## Nội dung được kiểm

- Phân biệt OpenAPI, springdoc, Swagger UI và HTTP client. Metadata→spec→UI→request thật, không tuyên bố docs tự tạo business implementation.
- Try it out/Execute gọi server đích và có side effect thật, không tự bỏ qua Security/nghiệp vụ.
- POM thực đọc thấy Boot 4.1.1/Java 21/MVC và chưa có springdoc. Matrix official mở 28/11 ghi Boot 4.1.x đi với springdoc 3.1.x–3.2.x, trang ví dụ 3.2.1. Snippet là hướng dẫn để thử, chưa cài/resolve/build app.
- Ví dụ OpenAPI JSON ghi rõ fragment chưa đầy đủ, không bị gọi là full spec. `required` xuất hiện khác với non-null; example không tự là default/range; schema annotation không tự enforce validation/output.
- DTO class theo style Lombok, không dùng record hoặc trả entity/secret trực tiếp. DTO minh họa không được tuyên bố đã hiện thực toàn contract required/runtime.
- Error body/schema khác success, wrapper/page giữ shape/metadata; code/docs phải khớp hợp đồng mong muốn, không sửa docs để hợp thức hóa bug.
- Bearer/auth configuration và export vẫn để Lesson 04; không nhồi nội dung đó thành yêu cầu chấm bài 3.

## Đề và kiểm cấu trúc

8 câu × 5 = 40đ, đạt từ 34/40. Mỗi câu có ô Trả lời trống; key có rubric từng ý và bảng coverage về bài. Không kiểm thuộc syntax, version, tên starter/path hoặc imports. Các câu đi từ luồng/công cụ đến input/output/error, metadata-runtime và drift; có dữ kiện để trả lời mà không đoán source bị giấu.

Có lượt rà soát độc lập, chỉ đọc ba file bài/đề/key: không phát hiện vấn đề cần sửa về kiến thức, thiếu ngữ cảnh hoặc tiêu chí ẩn; xác nhận mọi rubric cộng 5đ và Lesson 04 vẫn là bài cuối. Đây không phải kiểm chứng chạy app.

Kiểm bằng script: backup nguyên byte, code fences, JSON/XML fragments parse được, link local tồn tại, số câu/rubric và tổng điểm, điều hướng đúng bản mới. Đây là kiểm tài liệu, không compile DTO hoặc boot-test app, không gọi HTTP/runtime/Swagger UI thật.

## Nguồn và đồng bộ

Nguồn được đọc: springdoc official và compatibility matrix; OpenAPI Initiative/spec 3.1.1; Swagger Core annotations wiki, Swagger examples/responses/UI configuration; Spring MVC validation. Link ở gần nội dung. Tài liệu current có thể mới hơn project, không tự nâng framework hoặc khẳng định snippet đã chạy.

Đồng bộ riêng bài, bản lưu, đề/key và tài liệu điều hướng/QA của lượt này sang Vault Documents; backup bản đích khác nội dung trước khi copy, kiểm SHA-256 nguồn/đích. Không ảnh hưởng dữ liệu Python/FastAPI dành người học khác hoặc các bài trước.
