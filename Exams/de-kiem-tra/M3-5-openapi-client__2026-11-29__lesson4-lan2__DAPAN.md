# Đáp án và rubric · M3-5 Lesson 04 · Lần 2

**Tổng 40đ; đạt 34/40.** Mỗi câu 5 tiêu chí × 1đ. Chấp nhận diễn đạt tương đương có cùng ý. Không trừ vì thiếu tên annotation/lệnh. Không cho điểm nếu câu trả lời chỉ nói “Swagger lo”, “Spring tự xử lý” mà không nêu cơ chế hoặc bằng chứng.

## Rubric tổng quát

| Câu | Năm ý chấm, mỗi ý 1đ |
|---|---|
| 1 | Spec không thực thi auth (1); chỉ ra spec/runtime lệch (1); nêu hậu quả contract/security (1); sửa hoặc xác nhận runtime policy (1); kiểm spec và request runtime sau sửa (1) |
| 2 | Global security có thể kế thừa (1); `security: []` bỏ yêu cầu kế thừa ở operation (1); login public còn order protected (1); kiểm generated spec (1); annotation đơn lẻ chưa chứng minh output cuối (1) |
| 3 | Kiểm header/request thực gửi (1); nhận ra prefix kép có thể xảy ra (1); kiểm expiry (1); kiểm issuer/audience/signature/trust config (1); UI state không chứng minh token valid (1) |
| 4 | Nhận định đồng đội sai (1); docs và business API là path/policy riêng (1); runtime API vẫn phải kiểm đúng auth (1); chọn policy docs private phù hợp production (1); không mở rộng permit-all sang API (1) |
| 5 | Tên file không chứng minh format (1); kiểm HTTP status/redirect (1); kiểm content type/body hoặc JSON parse (1); kiểm path/schema/security mong đợi (1); nêu rủi ro chia sẻ spec HTML/sai môi trường/thông tin nhạy cảm (1) |
| 6 | UI và JSON là endpoint riêng (1); đánh giá rủi ro theo độ nhạy (1); nêu hai policy hợp lý (2); giữ nguyên auth business API khi chỉnh docs (1) |
| 7 | Gọi là contract drift/inconsistency (1); cần quyết định contract chuẩn (1); đồng bộ runtime và spec theo chuẩn (1); xác nhận response 404 thực (1); xác nhận spec/export thể hiện 404 đúng (1) |
| 8 | Đúng host/môi trường/version (1); path + input/output/errors (1); public/protected đúng (1); JSON sạch, không secret, parse được (1); đối chiếu API thật và nêu breaking change (1) |

## Gợi ý đáp án đầy đủ

### Câu 1

Không. `security` trong OpenAPI chỉ mô tả client cần gửi Bearer theo contract; nó không nằm trên đường request để xác minh token. Ở đây spec bảo protected nhưng runtime cho anonymous nên hai nguồn sự thật mâu thuẫn. Client có thể triển khai auth không đúng; nghiêm trọng hơn, nếu endpoint đáng lẽ cần bảo vệ thì dữ liệu đang bị lộ. Chốt policy mong muốn, sửa Security runtime nếu API phải protected hoặc sửa spec nếu API chủ đích public. Sau đó kiểm cả document sinh ra lẫn request thật không token/có token.

### Câu 2

Global `security` được áp dụng cho operations nếu operation không ghi đè, nên login có thể bị tài liệu mô tả nhầm là cần Bearer. OpenAPI `security: []` ở operation loại bỏ khai báo security cấp cao nhất cho operation đó. Sau khi sửa, xem operation `POST /api/auth/login` trong JSON: không có requirement kế thừa, còn `/api/orders` vẫn có Bearer. Chỉ đọc annotation chưa đủ vì global metadata, annotation khác, cấu hình springdoc hoặc output đã build có thể làm spec cuối khác dự kiến; runtime login cũng cần kiểm độc lập.

### Câu 3

Kiểm request/Network tab để thấy header Authorization thật và host đang gọi; kiểm token đưa vào là access token đúng môi trường. Nếu UI tự thêm prefix mà người dùng nhập cả `Bearer ` thì header có thể thành `Bearer Bearer ...`. Token hết hạn hoặc sai issuer/audience/chữ ký/key/trust configuration vẫn bị từ chối. Trạng thái Authorized chỉ cho biết UI giữ giá trị/đã chọn scheme, không xác nhận server chấp nhận credential.

### Câu 4

Nhận định sai. UI và spec là endpoints tài liệu; `/api/orders` là endpoint nghiệp vụ. Chúng có thể có policy riêng. Mở docs trong dev không tự đổi rule runtime của Orders; vẫn cần xác nhận `/api/orders` không token bị từ chối đúng như policy và token hợp lệ được xử lý theo quyền. Nếu production yêu cầu docs private, có thể cần auth/network restriction hoặc tắt cả UI lẫn JSON spec theo cấu hình đúng phiên bản. Không nới `anyRequest().permitAll()` hay làm API public chỉ để xử lý docs.

### Câu 5

Tên `openapi.json` chỉ là tên đường dẫn local; server có thể trả redirect rồi công cụ theo redirect đến trang login, hoặc proxy trả HTML error. Kiểm status/redirect, `Content-Type`, parse body thành JSON, rồi xác nhận các path/operation/schema/security mong đợi. File HTML không phải spec dùng được; spec JSON hợp lệ nhưng lấy nhầm host vẫn không đáng tin. Chia sẻ artifact chưa kiểm có thể làm frontend dùng nhầm contract, lộ route nội bộ hoặc commit nhầm thông tin nhạy cảm. Không gửi token thật vào artifact.

### Câu 6

Swagger UI và endpoint JSON `/v3/api-docs` là hai resource riêng; chặn một không tự chặn resource kia. OpenAPI thường không phải secret credential, nhưng route nội bộ, schema hoặc metadata có thể tăng khả năng dò tìm; đánh giá theo hệ thống, không coi mọi spec là bí mật tuyệt đối. Có thể (a) cho phép cả hai theo policy, ví dụ docs nội bộ qua mạng tin cậy; (b) yêu cầu authentication/authorization hoặc tắt cả UI và JSON ở production. Trong mọi cách, giữ rule auth cho `/api/**`; thay đổi docs không phải lý do mở API.

### Câu 7

Đây là contract drift: spec hứa một cách biểu diễn lỗi nhưng runtime trả cách khác. Team phải quyết định contract đúng theo thiết kế/client needs; sau đó chỉnh runtime hoặc spec để cùng khớp, cập nhật client nếu contract đã đổi. Bằng chứng gồm gọi API với order không tồn tại và nhận đúng status/body dự kiến; lấy spec JSON mới và xác nhận operation mô tả response 404 tương ứng. Có thể thêm review/CI sau này, nhưng không yêu cầu triển khai pipeline ở câu này.

### Câu 8

Checklist hợp lệ có thể gồm: lấy đúng spec từ đúng môi trường/build và ghi version; kiểm route/method/path/query/body; kiểm status, response/error schema; kiểm endpoint public/protected và Bearer; kiểm status/content-type/JSON parse cùng path mong đợi, không chứa token/secret; gọi API thật hoặc môi trường kiểm thử để đối chiếu hành vi. Ví dụ breaking change: đổi field `id` từ number sang string, xóa route, đổi field thành required, hoặc đổi semantics/status mà client phụ thuộc.

## Ranh giới khi chấm

- Không bắt học viên viết Java annotation, YAML hoàn chỉnh, SecurityFilterChain, curl/jq hay JUnit.
- Không yêu cầu chính sách docs production duy nhất; tính điểm các lựa chọn hợp lý nếu giữ business API an toàn và giải thích được.
- “UI Authorized” không đồng nghĩa server đã xác minh token; “file tải được” không đồng nghĩa JSON OpenAPI hợp lệ.
- Điểm bài chỉ đo hiểu biết lesson. Không tự kết luận đã thực hành/merge deliverable M3-5.
