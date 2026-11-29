# Kiểm chất lượng M3-5 Lesson 02 · 28/11/2026

## Phạm vi

Viết lại bài timeout/retry/error mapping cho người học đã nắm luồng Lesson 01 và muốn hiểu rộng, không đào sâu operator. Giữ bản trước ở `LESSON_02_TIMEOUT_RETRY_ERROR_MAPPING__TRUOC_2026_11_28.md`, giữ nguyên đề/bài làm cũ. Tạo đề `2026-11-28__lesson2-lan2` và đáp án/rubric riêng; sửa điều hướng README/kế hoạch/quy tắc chấm.

## Kiểm kiến thức

- Timeout giới hạn chờ, không chứng minh remote chưa làm gì; phân biệt attempt/overall ở mức quyết định, không bắt thuộc transport internals.
- Retry 1 là tối đa 2 calls; khoảng nghỉ nằm trong budget tổng. Policy số ms là minh họa, không hard realtime/SLA toàn inbound request.
- Policy chỉ retry nhóm lỗi đã chọn của GET read-only; 404/401/429/bad response có ý nghĩa riêng. Status mapping local là policy, không quy tắc bắt buộc cho mọi app.
- 429 có thể có Retry-After; không chờ 30 giây trong operation budget 1,8 giây hoặc gọi dồn ngay.
- Payment lost response không chứng minh chưa thu; chống trùng phải được provider hỗ trợ thật, cùng ý định/nội dung theo contract. Header tự đặt hoặc DB rollback không bảo đảm remote undo.
- Fallback phải có business contract, không bịa phí 0 hoặc âm thầm dùng quote cũ.
- Exception từ client trong MVC khác Security trước MVC; mapping không ép mọi lỗi kỹ thuật thành business AppException; không trả raw provider error/secret.
- Mock logic khác kiểm transport thật; bảng case là kế hoạch, chưa phải test đã chạy.

## Kiểm sư phạm và đề

Bài có tình huống chung, mỗi khái niệm có ví dụ/hậu quả, sơ đồ có diễn giải và mã giả gắn nhãn rõ không phải Java runnable. Bản code cũ là tài liệu tùy chọn; không dùng làm yêu cầu ngầm để chấm đề mới.

Đề 8 câu × 5 = 40đ, đạt từ 34/40. Mỗi câu có ô trả lời trống; đáp án có rubric từng ý và coverage về mục bài học. Câu 8 được chọn 2 trong 3 ca, rubric không yêu cầu phải làm cả 3 hoặc biết framework test. Không kiểm API tên riêng/status thuộc lòng. Chấm được cách nói thông thường có lý do, giữ nghiêm đúng đắn dữ liệu/quyền/side effect.

Có một lượt đọc độc lập cho bài/đề/đáp án: không phát hiện vấn đề cần sửa về kỹ thuật, thiếu dữ kiện hoặc yêu cầu ẩn; xác nhận 8 rubric đều cộng 5 điểm. Đây là review tài liệu, không phải kiểm thử runtime.

Nguồn đã mở: Spring retrieve/synchronous use/testing, Reactor RetryBackoffSpec, RFC 9110 và RFC 6585. Link ở gần nội dung tương ứng. Tài liệu online có thể mới hơn project; không nâng/sửa dependencies theo current docs.

## Giới hạn và bảo toàn

Không tạo hoặc chạy app/provider thật, không cài dependency, không compile code cũ như thể đó là code mới. Không chấm bài người học, không tạo snapshot điểm và không đổi 01/05/POM. Kiểm Markdown, JSON minh họa, link local, số câu, tổng từng rubric và backup trước/sau bằng script. Đồng bộ riêng các file của lượt này sang Vault Documents, giữ bản đích khác trước khi copy và kiểm hash nguồn/đích.
