# Kiểm nội dung bộ lý thuyết M3-2 → M3-4 · 2026-11-23

## Phạm vi thực sự được soạn

Ba file `LY_THUYET_HIEU_BAN_CHAT.md`, chia **4 + 4 + 3 lesson trong từng file**; một hướng dẫn đọc chung; điều hướng mới ở README mỗi module. Bài học/đề cũ giữ làm nguồn tùy chọn. Không tạo exam, bài giải, bài tập code hoặc thay đổi project.

Yêu cầu người học lần này là lý thuyết, nên không áp mặc định “mỗi lesson phải có đề mới”. Việc giữ đề cũ không có nghĩa bắt làm đề trong lộ trình đọc.

## Kiểm từng lesson và đối chiếu roadmap

| Lesson | Nội dung đã kiểm | Ranh giới cần giữ |
|---|---|---|
| Core 1 | Authentication/authorization, filter trước MVC, context | Credentials chưa phải danh tính đã được tin; không bắt thuộc mọi filter |
| Core 2 | User/Role, UserDetailsService, provider, password encoder | Không nói UserDetailsService tự so password; hash khác encryption; không nhận role tùy ý từ client |
| Core 3 | Chain/rule matching, 401/403, MVC advice, quyền sở hữu | permitAll không bỏ filter; API JSON khác browser redirect; URL authorization chưa đủ cho ownership |
| Core 4 | Session/stateless, CSRF, CORS, preflight | Cookie/Basic có thể cần CSRF dù stateless; CORS không là auth/firewall |
| JWT 1 | Header/payload/signature, claims, trust/algorithm/audience | Decode khác validate; payload không được bảo mật chỉ vì ký; claim bắt buộc theo contract |
| JWT 2 | Register/login/Bearer, decoder, authorities, key rotation | Không nói mọi role claim tự được hiểu; Resource Server không tự phát token hoặc kiểm mọi trạng thái user |
| JWT 3 | Refresh/rotation/replay/logout, storage | Không hứa revoke refresh làm access hết hạn ngay; transaction không tự hết race; lưu token có đánh đổi |
| JWT 4 | Role/scope/ownership, method security, giới hạn bằng chứng | Mock principal không chứng minh chữ ký; chỉ đọc chưa là bằng chứng auth chạy thật |
| OIDC 1 | OAuth2/OIDC/JWT, bốn vai trò, code/ID/access/local token | Browser không mặc định là client của backend flow; token Google không tự là quyền shopcore |
| OIDC 2 | Redirect/code exchange, state/nonce/PKCE, config, callback/lỗi | Hai kênh browser/backchannel; không gán PKCE tự động cho mọi confidential client; không bỏ state để chữa lỗi |
| OIDC 3 | Issuer/sub, local user, linking, quyền/session/token/logout | Không auto-link chỉ vì email; không tự cấp ADMIN; local logout khác provider logout |

Các điểm cần cho AI Engineering được nối bằng ví dụ tenant/tài liệu/quota và ranh giới quyền; không thay nội dung Backend bằng phần AI ngoài phạm vi. Các ví dụ này là diễn giải kiến trúc, không phải tính năng đã triển khai.

## Cách kiểm và giới hạn

- Đọc đối chiếu checklist M3-2/M3-3/M3-4 trong `01_LO_TRINH.md`, format có sẵn và yêu cầu lý thuyết mới nhất.
- Đối chiếu các khái niệm với Spring Security, IETF RFC, OIDC Core, Google và OWASP; link nguồn nằm trong từng lesson.
- Kiểm mỗi sơ đồ có diễn giải bằng lời, mỗi lesson có nguồn đọc/video gợi ý, tách ví dụ khỏi hiện trạng project.
- Kiểm liên kết local, code fence và số lesson bằng script; so sánh hash của roadmap/tiến độ; kiểm diff không chạm code hoặc Exams.
- POM chỉ được đọc: Boot 4.1.1/Java 21, đã có JPA/Flyway/PostgreSQL, chưa thêm Security. Sửa ghi chú POM cũ trong README Core cho khớp; không khẳng định đã chạy auth.

Đây là kiểm nội dung và cấu trúc Markdown, không phải kiểm thử app, render Mermaid bằng browser hoặc audit bảo mật triển khai thực tế. Không ghi nhận học xong, không chấm điểm và không đổi deliverable.

## File đọc đầu tiên

[Lộ trình lý thuyết Security → JWT → OAuth2/OIDC](README_LY_THUYET_SECURITY_JWT_OIDC.md).

## Bổ sung theo yêu cầu thu hẹp còn OAuth2/OIDC

Người học xác nhận đã từng làm Security/JWT, muốn một bài tổng hợp OAuth2/OIDC. Đã thêm [README_OAUTH2_OIDC_TONG_HOP.md](M3_4_OAuth2_OIDC/README_OAUTH2_OIDC_TONG_HOP.md), có 13 phần liên tiếp, không thêm đề/bài tập. Điều hướng M3-4 và hướng dẫn chung trỏ tới bản này; bản 3 lesson là lựa chọn chia nhỏ, không bắt đọc cả hai.

Kiểm bổ sung: phân biệt login/consent, grant/scope, backend/public client, hai kênh code flow; ID token/Google access/local credential; state/nonce/PKCE có ranh giới và điều kiện; discovery/keys tin cậy; Spring login/client/resource server; `(issuer,sub)` và linking; refresh/logout theo phạm vi; nguồn chính thức và liên hệ AI Engineering. Ví dụ HTTP/claims đều ghi rõ minh họa, không là cấu hình hay credential đang chạy.

Giữ nguyên điểm, trạng thái, bài làm, code và bài học cũ. Công cụ Goal vẫn trả Goal cũ ở trạng thái paused và không hỗ trợ resume/đổi objective qua schema hiện có; không ghi nhận đã tạo hoặc hoàn tất Goal mới.
