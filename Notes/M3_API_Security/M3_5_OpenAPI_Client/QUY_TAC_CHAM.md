# Quy tắc chấm M3-5

Lesson 01 dùng đề **TU_DUY_RONG ngày 25/11/2026, lesson1-lan3** và đáp án cùng tên. Không bắt code, Mono/operator/thread/scheduler, buffer hoặc từng lớp timeout; không lấy yêu cầu đề lần 2 áp vào lần 3.

Lesson 02 dùng đề **TU_DUY_RONG ngày 28/11/2026, lesson2-lan2** và đáp án cùng tên. Kiểm quyết định/luồng, biết tra policy và hiểu hậu quả; không bắt tên operator/exception, cấu hình transport, thuộc status hay viết JUnit.

Lesson 03 dùng đề **TU_DUY_RONG ngày 28/11/2026, lesson3-lan2** và đáp án cùng tên. Kiểm vai trò/contract, metadata khác runtime, schemas và drift. Không bắt code, cú pháp annotation, thuộc version/starter/URL hoặc generic internals.

Lesson 04 dùng đề **TU_DUY_RONG ngày 29/11/2026, lesson4-lan2** và đáp án cùng tên. Kiểm spec/runtime security boundary, token và Swagger UI, docs exposure, export JSON và contract verification. Không bắt annotation, curl/jq, SecurityFilterChain code, JUnit hoặc một policy production duy nhất. Không chấm yêu cầu ở đề cũ 07/10 thay cho rubric mới.

Mỗi đề hiện hành có 8 câu × 5 điểm; tổng 40, đạt từ 34/40.

1. Mỗi lesson 8 câu ×5 =40đ; normalize /40×100. Đạt từ 34/40, không làm tròn lên. Ngưỡng chung ≥85 đạt,55–84 ôn,<55 học lại.
2. Chấm ý nghĩa và bằng chứng theo rubric trong đáp án. Không trừ lỗi gõ/import/tên operator nếu mô tả đúng cơ chế. Cách khác an toàn được tính khi nêu giả định.
3. Không suy ra đã hiểu chỉ vì biết gọi `.retrieve()`; phải phân biệt lỗi upstream, local contract, timeout và retry side effect.
4. Retry mọi lỗi, timeout=remote chưa thực hiện, OpenAPI=Security enforcement, annotation=validation runtime là lỗi bản chất; trừ đúng phần rubric, không áp điều kiện đánh trượt bí mật.
5. Đề tư duy không yêu cầu full app hoặc thuộc JUnit. Được tra tài liệu; chỉ tính những ý đã viết, không tự bù ý theo kinh nghiệm dự án.
6. Khi chấm phải có snapshot nhận xét từng câu: làm được gì, thiếu gì, đáp án đầy đủ và cách sửa. Không ghi đè mất lịch sử.
7. Điểm lesson không tự chứng minh deliverable đã chạy và không tự chuyển module đạt.
