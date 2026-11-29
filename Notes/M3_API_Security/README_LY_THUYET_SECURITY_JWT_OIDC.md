# Security Core → JWT → OAuth2/OIDC — lộ trình đọc lý thuyết

**Điều chỉnh theo nền của bạn:** bạn đã từng làm và hiểu Security/JWT; phần muốn bổ sung là OAuth2/OIDC. Hãy đọc [một bài tổng hợp OAuth2/OIDC](M3_4_OAuth2_OIDC/README_OAUTH2_OIDC_TONG_HOP.md). Các đường đọc bên dưới là nguồn tra cứu, không bắt đọc lại toàn bộ.

> Yêu cầu hiện hành ngày 2026-11-23: học rộng để hiểu bản chất, giữ nền quan trọng cho Backend/AI Engineering; chưa làm bài tập hoặc kiểm tra cho ba module này. Các tài liệu có sẵn trước đó vẫn giữ để tra cứu.

## Đọc file nào, theo thứ tự nào?

| Thứ tự | File bài học | Chia lesson trong file |
|---|---|---|
| 1 | [M3-2 · Security Core](M3_2_Security_Core/LY_THUYET_HIEU_BAN_CHAT.md) | 1. Request và danh tính; 2. User/Role/password; 3. Rules và lỗi; 4. Session/CSRF/CORS |
| 2 | [M3-3 · JWT](M3_3_JWT/LY_THUYET_HIEU_BAN_CHAT.md) | 1. Cấu trúc và độ tin cậy; 2. Login/Bearer; 3. Refresh/logout; 4. Quyền và dữ liệu |
| 3 | [M3-4 · OAuth2/OIDC](M3_4_OAuth2_OIDC/LY_THUYET_HIEU_BAN_CHAT.md) | 1. Vai trò và token; 2. Google code flow; 3. User và quyền nội bộ |

Mỗi file chia lesson riêng bằng tiêu đề; không cần đọc hết ba module một lần. Các sơ đồ đều có giải thích luồng, bảng so sánh, ví dụ shopcore và tài liệu chính thức/video gợi ý cho từng lesson. Video là cụm từ tìm kiếm, không phải video đã được xem và kiểm chứng.

## Nối với những gì bạn đã học

Bạn đã biết Controller → Service → Repository và cách xử lý AppException. Bây giờ thêm lớp Security trước MVC, xem token là một dạng bằng chứng, rồi xem provider giúp xác nhận danh tính ra sao.

```mermaid
flowchart TD
    A[Đăng nhập local hoặc qua OIDC provider] --> B[Danh tính được xác minh]
    B --> C[Liên kết user và quyền nội bộ]
    C --> D[Phiên đăng nhập hoặc token theo thiết kế]
    D --> E[Request tiếp theo qua Security]
    E --> F[Kiểm quyền API và tài nguyên]
    F --> G[Controller - Service - Repository]
```

Đây là sơ đồ ghép các khái niệm, không phải một cấu hình có sẵn. Người dùng login local hoặc qua provider; app xác định local user/quyền; request sau trình session hoặc token; Security kiểm danh tính/quyền rồi nghiệp vụ tiếp tục. Service vẫn bảo vệ quyền sở hữu dữ liệu.

## Phần quan trọng cần giữ

- Authentication khác authorization; credentials khác danh tính đã xác minh.
- Decode JWT khác validate; chữ ký đúng chưa đủ nếu sai issuer, audience, thời hạn hoặc mục đích.
- Logout/refresh không tự làm mọi access JWT cũ hết hiệu lực ngay.
- Stateless không tự chống CSRF; CORS không thay kiểm danh tính/quyền.
- Google ID token, Google access token và token local có mục đích khác nhau.
- External identity đã xác minh không tự cấp local ADMIN; quyền tài liệu/tenant vẫn do ứng dụng kiểm.

Không cần thuộc mọi filter, DSL/import, tự viết thư viện mật mã, tự host Authorization Server hoặc dựng project mới ở lộ trình đọc này. Khi triển khai thật, phải kiểm cấu hình và hành vi thực tế; đọc xong chưa là bằng chứng auth end-to-end đã chạy.

## Quan hệ với tài liệu cũ và tiến độ

Ba file `LY_THUYET_HIEU_BAN_CHAT.md` là điểm bắt đầu mới. Các file `LESSON_*.md`, `LESSON_PLAN.md`, `QUY_TAC_CHAM.md` và đề cũ là bộ tài liệu thực hành/kiểm tra đã có, không bị xóa hoặc sửa bài làm.

Không có đề/bài tập mới trong lần soạn này. `01_LO_TRINH.md` và `05_TIEN_DO.md` được giữ nguyên; không tự tick, chấm hoặc xác nhận deliverable.

Nguồn được đối chiếu ngày 2026-11-23: Spring Security, IETF RFC, OpenID Foundation, Google và OWASP, được dẫn ngay trong từng lesson. Tài liệu Spring online có thể khác phiên bản project; phần này dạy khái niệm, không yêu cầu nâng dependency. Xem [báo cáo kiểm nội dung](QUALITY_REVIEW_LY_THUYET_2026_11_23.md).
