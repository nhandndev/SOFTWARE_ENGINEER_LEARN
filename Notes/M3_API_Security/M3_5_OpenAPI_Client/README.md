# M3-5 · External API Client & OpenAPI

[Ghi chú tích hợp API/Security/lỗi giữa các module](../README_TICH_HOP_CONTRACT.md).

> Soạn sẵn, không đổi tiến độ hoặc coi các module trước đã đạt. Không sửa POM/code shopcore thay người học.

Bạn biết nhận request qua Controller → Service → Repository. Bài này thêm một nhánh: **Service gọi hệ thống khác, nhưng vẫn chịu trách nhiệm về hợp đồng API của mình**.

| Lesson | Nội dung | Đề | Bài giải và rubric |
| --- | --- | --- | --- |
| 1 | [WebClient và luồng gọi external API — viết lại 25/11/2026](LESSON_01_WEBCLIENT_EXTERNAL_API_FLOW.md) | [Đề 1 hiện hành · tư duy rộng lần 3](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-25__lesson1-lan3.md) | [Giải và rubric lần 3](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-25__lesson1-lan3__DAPAN.md) |
| 2 | [Timeout, retry và error mapping — viết lại 28/11/2026](LESSON_02_TIMEOUT_RETRY_ERROR_MAPPING.md) | [Đề 2 mới · tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson2-lan2.md) | [Giải 2 và rubric mới](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson2-lan2__DAPAN.md) |
| 3 | [OpenAPI, springdoc và DTO contract — viết lại 28/11/2026](LESSON_03_OPENAPI_SPRINGDOC_CONTRACT.md) | [Đề 3 mới · tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson3-lan2.md) | [Giải 3 và rubric mới](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson3-lan2__DAPAN.md) |
| 4 | [Bearer, Swagger UI, export và kiểm contract — viết lại 29/11/2026](LESSON_04_BEARER_EXPORT_VERIFICATION.md) | [Đề 4 hiện hành · tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-29__lesson4-lan2.md) | [Giải và rubric lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-29__lesson4-lan2__DAPAN.md) |

## Cách học phù hợp với bạn

14h roadmap chia bốn buổi khoảng 3.5h. Mỗi bài có flow kèm giải thích, code theo trách nhiệm, tình huống đúng/sai và tài liệu liên quan. Không bắt thuộc tên operator/import; cần dự đoán được kết quả khi provider chậm/hỏng hoặc docs khác runtime.

Lesson 01 được viết lại ngày 25/11/2026 theo hướng học hiện hành: hiểu rộng, nắm bản chất và giữ nghiêm contract/dữ liệu/bảo mật. Bài giữ phần giải thích chi tiết, code theo luồng và các ví dụ sai. Riêng phần lý thuyết Lesson 01 dự kiến 90–120 phút; khung 14h toàn module còn gồm ôn và thực hành.

Đề hiện hành Lesson 01 là **lần 3**, theo yêu cầu học tư duy rộng, không cần quá sâu: **8 tình huống × 5 = 40đ**, đạt từ 34/40. Trả lời bằng lời, không bắt code, Mono/operator/thread, phân tầng timeout hay buffer. Vẫn kiểm luồng, trách nhiệm, DTO/contract, credential, lỗi, chờ có giới hạn và ranh giới rollback local/remote. Bài học giữ chi tiết để tra cứu, không phải mọi chi tiết trong bài đều là yêu cầu chấm.

Lesson 02 được viết lại ngày **28/11/2026**, tập trung ba quyết định: chờ bao lâu, retry khi nào và trả lỗi ra sao. Có timeline, policy tra cứu, sơ đồ diễn giải và mã giả; code Reactor cũ giữ ở [bản lưu Lesson 02](LESSON_02_TIMEOUT_RETRY_ERROR_MAPPING__TRUOC_2026_11_28.md) để tra khi thực hành. Đề mới Lesson 02 là **TU_DUY_RONG lần 2, 8×5=40đ**, không bắt code/operator hoặc học thuộc status.

Lesson 03 viết lại ngày **28/11/2026** theo tư duy rộng: hiểu OpenAPI/springdoc/Swagger UI, đọc input/status/body/error, phân biệt mô tả với runtime và phát hiện contract drift. Có DTO class, spec fragment và sơ đồ kèm giải thích. Đề mới **TU_DUY_RONG lần 2, 8×5=40đ**, không bắt code, syntax annotation hoặc thuộc dependency/version.

Lesson 04 được viết lại ngày **29/11/2026** theo tư duy rộng: Bearer trong OpenAPI khác xác minh token runtime; docs public khác API public; kiểm nội dung export; phát hiện contract drift và review spec trước khi gửi client. Đề mới **TU_DUY_RONG lần 2, 8×5=40đ**, không bắt annotation, curl/jq, SecurityFilterChain hay JUnit. Lesson này là bài cuối trong bốn lesson của M3-5. Bản cũ và đề 07/10 được giữ nguyên để tra lịch sử; chấm theo rubric lần 2 mới.

Bản Lesson 01 trước lần viết lại được giữ tại [bản lưu 25/11/2026](LESSON_01_WEBCLIENT_EXTERNAL_API_FLOW__TRUOC_2026_11_25.md); đề ngày 07/10/2026 và [đề lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-25__lesson1-lan2.md) cùng bài làm cũ được giữ nguyên. Chấm lần 3 theo rubric lần 3, không đòi thêm yêu cầu kỹ thuật sâu từ bản trước.

## Quyết định phạm vi

- Chọn **WebClient**, không dạy thêm cả OpenFeign. Không chuyển shopcore MVC sang WebFlux server. `.block()` chỉ ở boundary đồng bộ của MVC, không trên reactive event loop.
- Bối cảnh xuyên suốt: lấy báo giá vận chuyển. Carrier là **hợp đồng giả lập để học**, không phải dịch vụ công khai có thể gọi được. Host `.example` không phải API đang hoạt động.
- DTO class, BigDecimal cho tiền, AppException/ErrorCode ở biên nghiệp vụ theo style bạn đã dùng.
- Giữ Boot4.1.1/Java21 hiện tại. Boot starter theo BOM; springdoc3.x dành Boot4, xem compatibility trước khi thêm. Không pin dependency từ tutorial Boot2/3.
- Không contract-first codegen, không circuit breaker platform, không reactive chuyên sâu, không gọi model AI thật. Liên hệ AI chỉ để hiểu timeout, retry và chi phí external request.

[Kế hoạch coverage](LESSON_PLAN.md) · [Quy tắc chấm](QUY_TAC_CHAM.md) · [Kiểm chất lượng bộ bài trước đây](QUALITY_REVIEW.md) · [Kiểm chất lượng Lesson 01 mới](QUALITY_REVIEW_LESSON_01_2026_11_25.md).

[Kiểm chất lượng Lesson 02 viết lại](QUALITY_REVIEW_LESSON_02_2026_11_28.md). Đề/bài làm Lesson 02 cũ ngày 07/10/2026 được giữ riêng, không chấm bản mới bằng rubric cũ.

[Kiểm chất lượng Lesson 03 viết lại](QUALITY_REVIEW_LESSON_03_2026_11_28.md) · [Bản lưu Lesson 03](LESSON_03_OPENAPI_SPRINGDOC_CONTRACT__TRUOC_2026_11_28.md). Đề/bài làm Lesson 03 cũ ngày 07/10 được giữ nguyên; dùng rubric đúng bản lần 2 mới.

[Kiểm chất lượng Lesson 04 viết lại](QUALITY_REVIEW_LESSON_04_2026_11_29.md) · [Bản lưu Lesson 04](LESSON_04_BEARER_EXPORT_VERIFICATION__TRUOC_2026_11_29.md). Đề/bài làm Lesson 04 cũ ngày 07/10 được giữ nguyên; dùng rubric lần 2 mới để chấm đề hiện hành.
