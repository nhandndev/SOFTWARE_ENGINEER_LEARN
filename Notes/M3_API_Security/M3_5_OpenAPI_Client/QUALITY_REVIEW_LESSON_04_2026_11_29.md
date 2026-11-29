# Kiểm tra chất lượng · M3-5 Lesson 04 · 2026-11-29

## Phạm vi

Đã viết lại Lesson 04 theo hướng hiểu rộng và nắm ranh giới quan trọng, không biến phần cuối module thành bài nhớ syntax. Đề tư duy rộng mới có 8 tình huống × 5 điểm. Bản cũ được giữ riêng tại [bản trước 29/11/2026](LESSON_04_BEARER_EXPORT_VERIFICATION__TRUOC_2026_11_29.md).

## Ma trận kiến thức ↔ bài học ↔ đề

| Kiến thức cần nắm | Lesson | Câu đề |
|---|---|---|
| OpenAPI/springdoc/UI/runtime là các thành phần khác vai trò | 1 | 1, 4 |
| HTTP Bearer mô tả credential; runtime mới xác thực | 2–3 | 1–3 |
| Security kế thừa/global override, operation public | 2 | 2 |
| UI Authorized không chứng minh token hợp lệ | 3 | 3 |
| Docs visibility tách biệt quyền API và policy theo môi trường | 4 | 4, 6 |
| Export cần kiểm response thật, JSON và nội dung thiết yếu | 5 | 5, 8 |
| Contract drift và đối chiếu spec với API runtime | 6 | 1, 7, 8 |
| Secret, đúng host/version và breaking change | 3, 5, 7 | 5, 8 |

## Kiểm tra độ phù hợp với lộ trình

- Phủ checklist M3-5 liên quan Lesson 04: Bearer scheme, Swagger UI, export `openapi.json`, kiểm contract.
- Dựa trên Lesson 03 về metadata/spec/UI và contract; không lặp lại toàn bộ sinh OpenAPI hay client external.
- Bám roadmap và shopcore: nêu rõ Boot 4.1.1 là bối cảnh, không tự thêm dependency hoặc tuyên bố code đã chạy.
- Không yêu cầu đọc token thật, đưa credential vào tài liệu, hoặc mở rộng rule API để sửa quyền docs.
- Không yêu cầu thuộc cú pháp annotation/config/commands hoặc triển khai tests; vẫn yêu cầu nêu bằng chứng runtime/spec đủ để phân biệt mô tả với thực thi.
- Là lesson 4/4, lesson cuối của M3-5; không phải xác nhận module đạt hoặc deliverable hoàn thành.

## Kiểm tra đề và rubric

- Tám câu đều cung cấp tình huống, hành động cần trả lời và ranh giới cần xét; mỗi câu tối đa 5 điểm.
- Rubric cho mỗi câu tổng đúng 5, đề tổng 40, ngưỡng 34/40 theo quy tắc module.
- Mỗi câu có đáp án giải thích và bằng chứng chấm được; đáp án không bắt một lựa chọn production duy nhất khi có nhiều policy hợp lý.
- Không có nội dung cần học mới ngoài lesson; không hỏi cấu hình chưa dạy như cú pháp cụ thể.
- Không dùng điểm bài để suy ra deliverable đã chạy hoặc trạng thái module.

## Kiểm chứng nguồn và giới hạn

- OpenAPI 3.1.1 quy định HTTP bearer scheme, Security Requirement và ý nghĩa khai báo security cấp operation; nguồn: [OpenAPI Specification](https://spec.openapis.org/oas/v3.1.1.html).
- springdoc tạo API description từ ứng dụng Spring; Swagger UI và `/v3/api-docs` là các bề mặt khác nhau; nguồn: [springdoc Getting Started](https://springdoc.org/getting-started.html).
- Authorization runtime thuộc Spring Security; nguồn: [Spring Security authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html).
- Nguồn được kiểm tra ngày 2026-11-29. Tài liệu không pin version dependency; trước khi thực hành phải kiểm compatibility Boot 4.1.x/springdoc hiện hành.
- Không chạy ứng dụng hoặc kiểm endpoint thật trong lần tạo tài liệu này. Nội dung chỉ được kiểm tĩnh về coverage, điểm, liên kết và cấu trúc.
