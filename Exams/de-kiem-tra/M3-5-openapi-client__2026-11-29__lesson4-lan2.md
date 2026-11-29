# M3-5 · Lesson 04 — Bearer, Swagger UI và kiểm contract · Lần 2

> Chế độ **TU_DUY_RONG** · 8 câu × 5đ = 40đ · đạt từ 34/40 · khoảng 35–50 phút. Trả lời bằng lời; không cần viết annotation, curl, jq hay SecurityFilterChain. Chỉ chấm điều bạn nêu rõ, không tự bù ý.

## Quy ước chung

- OpenAPI mô tả API; Swagger UI đọc spec và có thể gửi HTTP request thật; Spring Security runtime mới áp dụng authentication/authorization.
- `bearerAuth` là HTTP Bearer JWT cho API của Shopcore. Không cần tạo hay dán token thật để làm đề.
- Giả sử các cấu hình runtime trong từng câu là chính xác như đề mô tả. Nếu có global OpenAPI security thì nói rõ ảnh hưởng kế thừa.
- Không yêu cầu thuộc cú pháp hoặc chọn chính sách production duy nhất. Cần giải thích trade-off và bằng chứng kiểm chứng.

## Câu 1 — Spec nói cần JWT, runtime thì không (5đ)

Spec của `GET /api/orders` gắn HTTP Bearer scheme. Nhưng security runtime của môi trường đang chạy cho phép request ẩn danh. Client gửi request không token và nhận dữ liệu.

Giải thích: token có được xác minh chỉ vì spec mô tả Bearer không; hai thành phần nào đang bất đồng; việc này gây rủi ro gì cho client/người vận hành; cần kiểm tra/sửa ở đâu để lời mô tả và quyền thật khớp nhau?

**Trả lời:**

## Câu 2 — Endpoint login bị ghi thành protected (5đ)

API có global security yêu cầu Bearer. `/api/orders` cần token, còn `POST /api/auth/login` phải public để lấy token. Spec được sinh ra vẫn hiển thị login cần Bearer.

Giải thích vì sao login có thể kế thừa yêu cầu; `security: []` ở operation có ý nghĩa gì trong OpenAPI; sau khi sửa metadata, bạn sẽ kiểm bằng chứng nào; vì sao chỉ nhìn annotation Java chưa đủ?

**Trả lời:**

## Câu 3 — Swagger UI báo Authorized nhưng API trả 401 (5đ)

Developer nhấn Authorize, sau đó gọi protected endpoint nhưng nhận 401. UI không thể tự chứng minh token hợp lệ.

Nêu hai kiểm tra đầu tiên ở request thực gửi và credential; giải thích khả năng gửi `Bearer Bearer ...`; nêu hai thuộc tính của token/runtime có thể khiến token vẫn bị từ chối; phân biệt vì sao UI hiện Authorized không bác bỏ các khả năng đó.

**Trả lời:**

## Câu 4 — Mở được docs có nghĩa API đã public? (5đ)

Trong dev, `/swagger-ui` và `/v3/api-docs` mở được khi không đăng nhập. Nhưng `/api/orders` vẫn yêu cầu JWT. Một đồng đội nói mở docs như vậy đã làm API mất bảo vệ.

Đánh giá nhận định; phân biệt docs visibility với API authorization; nêu điều cần kiểm trong runtime; nói cách xử lý nếu policy yêu cầu docs private ở production mà API vẫn giữ nguyên bảo vệ.

**Trả lời:**

## Câu 5 — File `openapi.json` thực ra là trang HTML (5đ)

Export command tạo file tên `openapi.json`, nhưng mở ra thấy HTML trang đăng nhập. Lệnh vẫn báo hoàn tất tải file.

Giải thích vì sao tên file và việc tải xong chưa chứng minh export thành công; nêu ít nhất ba bằng chứng cần kiểm trước khi dùng/chia sẻ file; nói redirect/login có thể đã xảy ra thế nào; nêu một rủi ro khi đưa file export chưa kiểm vào Git hoặc gửi client.

**Trả lời:**

## Câu 6 — Ẩn UI nhưng JSON spec còn public (5đ)

Production đã chặn Swagger UI bằng authentication. Người ngoài vẫn tải được `/v3/api-docs` và thấy route nội bộ, mô hình response cùng thông tin security của API.

Vì sao chặn UI chưa chắc chặn được spec; đánh giá mức độ rủi ro theo nội dung thực tế (không mặc định mọi spec đều là bí mật); nêu hai policy có thể chọn cho cả UI/spec; giải thích điều gì tuyệt đối không nên làm với rule bảo vệ API khi sửa chuyện docs.

**Trả lời:**

## Câu 7 — Spec và API trả kết quả khác nhau (5đ)

Spec hứa `404` khi order không tồn tại. API hiện trả `200` với body `{ "data": null }`. Frontend đã viết theo spec và báo lỗi khi tích hợp.

Gọi tên vấn đề ở mức khái niệm; nêu vì sao sửa riêng tài liệu hoặc riêng runtime mà không xác định contract chuẩn có thể chưa giải quyết được; đề xuất cách chốt và đồng bộ lời hứa; nêu hai bằng chứng sau thay đổi để giảm nguy cơ lệch lại.

**Trả lời:**

## Câu 8 — Review trước khi gửi spec cho frontend (5đ)

Bạn chuẩn bị gửi OpenAPI JSON mới cho frontend để họ cập nhật client. Hãy nêu một checklist ngắn gồm năm kiểm tra có giá trị nhất: đúng môi trường/phiên bản, path/input/output, security, nội dung export/secret, và cách xác nhận spec khớp API. Nêu thêm một ví dụ thay đổi có thể phá client.

**Trả lời:**

---

Lesson: [Lesson 04](../../Notes/M3_API_Security/M3_5_OpenAPI_Client/LESSON_04_BEARER_EXPORT_VERIFICATION.md). Đáp án/rubric ở file cùng tên có hậu tố `__DAPAN`. Bài này chỉ kiểm tư duy Lesson 04; điểm bài không chứng minh deliverable M3-5 đã chạy hoặc được merge.
