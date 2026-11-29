# M3-5 · Lesson 04: Bearer, Swagger UI, export và độ tin cậy của contract

> Đây là lesson cuối của M3-5. Mục tiêu không phải thuộc annotation hay lệnh export, mà là biết API đang hứa điều gì, token đi đâu, và cần bằng chứng nào trước khi tin vào tài liệu sinh tự động.

## Bạn sẽ trả lời được

- OpenAPI mô tả xác thực thế nào; thành phần nào mới thực sự cho phép/từ chối request?
- Vì sao Swagger UI hiện “Authorize” nhưng API vẫn có thể trả 401 hoặc 403?
- Làm sao nhận ra file `openapi.json` thật sự là spec, không phải trang HTML/error?
- Làm sao phát hiện spec lệch API đang chạy và quản lý được thay đổi contract?

**Không thuộc phạm vi:** học lại JWT/OAuth, tự viết toàn bộ SecurityFilterChain, nhớ cú pháp jq/curl, viết bộ test JUnit, hay xác nhận deliverable shopcore đã chạy. Ví dụ dưới đây để đọc và suy luận; shopcore hiện chưa được xác nhận có cấu hình springdoc/security của phần này.

## 1. Bốn thứ thường bị gọi lẫn là “Swagger”

| Thành phần | Vai trò | Không làm thay |
|---|---|---|
| OpenAPI document | Mô tả endpoint, input/output, lỗi và security scheme | Không validate token hay gọi API |
| springdoc | Đọc ứng dụng Spring và tạo OpenAPI document | Không bảo đảm mô tả tự động đúng ý nghiệp vụ |
| Swagger UI | Giao diện đọc spec và thử gửi HTTP request | Không tự đăng nhập, cấp quyền hay làm API an toàn |
| Spring Security runtime | Kiểm tra authentication/authorization khi request tới app | Không tự sửa nội dung spec cho đúng |

Luồng tổng quát:

```text
Spring MVC endpoints + annotations/config
                    ↓ springdoc tạo
             OpenAPI document (JSON)
               ↙              ↘
     Swagger UI đọc         Client/tool đọc
          ↓ Try it out             ↓ gửi HTTP
          └──────── request tới Spring Security ────────┘
```

Giải thích mũi tên: springdoc quan sát cấu trúc app để tạo **bản mô tả**; UI hiển thị bản đó. Khi bấm “Try it out”, UI trở thành một HTTP client và gửi request thật đến host đang mở. Request vẫn đi qua mạng, security filter, controller và các xử lý thường lệ. OpenAPI không đứng giữa request để cấp quyền.

## 2. Mô tả Bearer JWT trong OpenAPI

HTTP Bearer scheme thường được mô tả tương đương như sau:

```yaml
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT

paths:
  /api/orders:
    get:
      security:
        - bearerAuth: []
```

- `bearerAuth` là tên định danh trong tài liệu. Operation tham chiếu phải dùng đúng tên.
- `type: http` và `scheme: bearer` mô tả cách gửi header `Authorization: Bearer <token>`.
- `bearerFormat: JWT` chỉ là gợi ý cho người đọc/công cụ. Nó **không xác minh chữ ký, issuer, audience, hạn dùng hay role**.
- `security` ở operation nói request này cần scheme được mô tả. `bearerAuth: []` không có nghĩa endpoint public; mảng rỗng ở đây chỉ không khai báo OAuth scope.

OpenAPI hỗ trợ khai báo security ở cấp toàn tài liệu hoặc từng operation. Nếu có global requirement, `security: []` tại operation sẽ bỏ yêu cầu kế thừa cho operation đó; một requirement object rỗng `{}` biểu thị cho phép truy cập anonymous. Vì hai cách biểu diễn khác ý nghĩa, khi có endpoint public như login cần xem **spec đã sinh ra** để xác nhận kết quả, đừng đoán từ annotation Java.

Không cần gắn global Bearer cho mọi operation nếu có login/health/public endpoint và chưa mô tả ngoại lệ rõ. Chọn cách khai báo sao cho tài liệu nói đúng quyền thực tế.

## 3. Ai cấp token, ai kiểm token?

```text
Client/UI ── lấy access token từ flow đăng nhập ──> Authorization Server
Client/UI ── Authorization: Bearer <access token> ─> Shopcore API
Shopcore Security runtime ── kiểm token + quyền ──> cho qua hoặc từ chối
```

Swagger UI chỉ giúp gắn thông tin Authorization vào request thử. Nó không tự lấy token trừ khi một OAuth flow được cấu hình có chủ đích; bài này chỉ cần hiểu nhập token vào UI **không làm token hợp lệ**. Runtime mới kiểm chữ ký/trust configuration và authorization policy.

- `401 Unauthorized`: thiếu hoặc không xác thực được credential theo policy của API.
- `403 Forbidden`: đã xác thực nhưng không đủ quyền, theo policy đang áp dụng.
- UI hiện trạng thái Authorized chỉ nói UI có giá trị để gửi; không chứng minh token hợp lệ, đúng issuer/audience, chưa hết hạn hoặc có role cần thiết.
- Với HTTP Bearer, UI thường tự thêm tiền tố `Bearer`. Nếu nhập cả chữ Bearer vào ô token, có thể gửi thành `Bearer Bearer ...`; xem header request thực tế khi gặp lỗi.

Chỉ dùng access token phù hợp môi trường. Không đưa token thật vào `@Schema` example, spec đã commit, screenshot hoặc trang Swagger không tin cậy. Nút Try it out gửi request thật; thao tác POST/DELETE có thể thay đổi dữ liệu thật.

## 4. Tài liệu public và API public là hai quyết định riêng

Mở `/swagger-ui` hoặc `/v3/api-docs` không đồng nghĩa mở `/api/orders`. Ngược lại, giấu giao diện UI không đảm bảo spec JSON cũng được bảo vệ. Có thể chọn policy khác nhau theo môi trường:

| Môi trường/tình huống | Câu hỏi cần quyết định |
|---|---|
| Local/dev | Có tiện cho developer đọc và thử docs không? API vẫn giữ policy riêng nào? |
| Staging | Ai được xem spec, UI đang gọi đúng host staging chưa, token có phải token staging không? |
| Production | Spec/UI cần public, giới hạn mạng, cần auth, hay tắt? Có lộ thông tin vận hành nhạy cảm không? |

Nếu docs bị 401, hãy xác định request nào bị chặn (UI asset hay JSON spec), policy nào đang áp dụng và security chain nào match path đó. Sửa allowlist docs thật hẹp nếu policy muốn public; không bỏ bảo vệ toàn ứng dụng bằng `anyRequest().permitAll()` chỉ để làm UI mở được. Nếu tắt docs ở production, cân nhắc cả UI lẫn endpoint JSON theo đúng cấu hình/version dùng thật.

## 5. Export `openapi.json`: kiểm nội dung, không chỉ tên file

Trong springdoc, endpoint JSON thường là `/v3/api-docs`; Swagger UI đọc document đó. Khi export, cần xác minh:

1. HTTP response thực sự thành công theo policy mong đợi; redirect sang login không được nhầm là thành công.
2. `Content-Type` và body là JSON OpenAPI, không phải HTML, proxy error hay trang đăng nhập.
3. JSON parse được và có các path/operation mình mong đợi.
4. Endpoint protected có Bearer requirement; endpoint public không bị đánh dấu protected nhầm.
5. Response, schema và status mô tả khớp contract đã định.
6. File không chứa secret, token hoặc dữ liệu nhạy cảm trước khi lưu/chia sẻ.

Ví dụ ý tưởng: nếu công cụ tải được một file tên `openapi.json` nhưng response là trang login HTML, file extension không biến nội dung thành OpenAPI. Một lệnh trả exit code thành công cũng chưa chứng minh contract đúng; cần kiểm status/body rồi đọc spec.

**Khi nào lưu spec vào Git?** Chỉ khi team có quy trình review/versioning cho artifact đó. Generated spec có thể giúp xem contract diff hoặc gửi cho client generator, nhưng nên regenerate từ nguồn và review thay đổi; đừng ghi đè bản đã duyệt bằng export chưa kiểm tra. Không phải mọi repo đều bắt buộc commit spec.

## 6. Kiểm contract tài liệu với hành vi thật

Tài liệu sinh tự động vẫn có thể sai hoặc thiếu vì annotations không nắm hết quy tắc nghiệp vụ. Kiểm các cặp “spec nói” và “API làm”:

| Contract cần so | Ví dụ cần đối chiếu |
|---|---|
| Path + method | Spec có `GET /api/orders/{id}`; app có đúng route đó không? |
| Request | Path/query/body, field bắt buộc và kiểu dữ liệu có cùng ý nghĩa không? |
| Response | Status và JSON shape có khớp success/error thực tế không? |
| Security | Operation protected/public trong spec có khớp runtime policy không? |
| Host/environment | UI, client hoặc file export có đang trỏ đúng local/staging/prod không? |

Đây là contract drift: client tin tài liệu A nhưng server đang hành xử theo B. Ví dụ spec ghi `404` cho resource không có, runtime lại trả `200` với body rỗng; hoặc spec ghi endpoint public trong khi runtime yêu cầu JWT. Hậu quả là client viết theo lời hứa sai, lỗi chỉ lộ khi tích hợp.

Một cách nghĩ gọn:

```text
Nguồn mô tả (annotations/config) → spec được sinh → client/UI hiểu contract
                                            ↘ so sánh với API runtime
Mục tiêu: lời hứa trong spec = hành vi mà API thực sự cam kết
```

Khi phát hiện lệch, xác định nguồn đúng theo quyết định sản phẩm, rồi sửa metadata/runtime tương ứng và kiểm lại. Không “sửa spec cho đẹp” nếu runtime vẫn khác; cũng không sửa runtime mà quên cập nhật contract.

## 7. Checklist tư duy khi giao spec cho frontend/client

Trước khi gửi spec hoặc dùng nó sinh client, tự hỏi:

- Đây có phải JSON OpenAPI từ đúng build/môi trường không?
- Có đúng base URL và version contract không?
- Client biết endpoint nào cần Bearer và endpoint nào public không?
- Request/response/error schema có đủ để client xử lý các trường hợp chính không?
- Có breaking change nào không: xóa/đổi route, đổi kiểu field, siết field bắt buộc, đổi status/meaning?
- Có token, API key, internal hostname hay dữ liệu thật lọt vào artifact không?
- Bằng chứng nào xác nhận spec và runtime vẫn cùng lời hứa?

Đổi mô tả/summary thường không làm hỏng client. Đổi route, kiểu field, required-ness hoặc semantics có thể làm client cũ hỏng dù JSON vẫn parse được. Review contract nên xét ý nghĩa thay đổi, không chỉ nhìn file có hợp lệ về cú pháp.

## 8. Những gì bạn cần nhớ và những gì chỉ cần tra

**Cần hiểu:** OpenAPI là bản mô tả; Swagger UI gửi HTTP; Bearer scheme không xác minh JWT; Security runtime mới quyết định; docs visibility khác API authorization; export phải kiểm body và contract; generated docs cần đối chiếu runtime.

**Có thể tra khi làm:** tên annotation/property theo phiên bản, endpoint đổi bằng config, lệnh curl/jq, cách bật/tắt docs, chi tiết tool generate client. shopcore hiện dùng Spring Boot 4.1.1/Java 21; kiểm tương thích springdoc hiện hành trước khi thêm dependency, không chép version từ tutorial cũ.

## Tài liệu và video

- [OpenAPI Specification 3.1.1](https://spec.openapis.org/oas/v3.1.1.html): `Security Scheme`, `Security Requirement`, kế thừa security và HTTP Bearer.
- [springdoc: Getting Started](https://springdoc.org/getting-started.html): tích hợp Spring Boot, Swagger UI và URL JSON `/v3/api-docs`.
- [Spring Security: Authorize HTTP Requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html): authorization được thực thi ở runtime/filter chain.
- Video tùy chọn: tìm `OpenAPI security schemes bearer authentication Swagger UI Spring Boot springdoc`. Chọn nội dung giải thích rõ docs chỉ mô tả; version tutorial phải tương thích major Spring Boot đang dùng.

## Câu tự kiểm tra trước khi làm đề

1. Nếu OpenAPI ghi Bearer nhưng endpoint runtime đang `permitAll`, token có được xác minh không? Vì sao?
2. Nếu UI hiện Authorize nhưng request bị 401, nêu hai thứ cần kiểm đầu tiên.
3. File tên `openapi.json` nhưng bên trong là HTML login: vì sao không thể gọi đây là export thành công?
4. Nếu UI bị bảo vệ còn `/v3/api-docs` public, điều gì vẫn có thể bị lộ?
5. Spec và API trả khác status: sửa mỗi annotation có đủ không? Nêu cách xác minh sau khi sửa.

### Tóm tắt một dòng

> **OpenAPI nói API hứa gì; Swagger UI giúp xem/gửi request; Spring Security mới quyết định request được phép hay không; export chỉ đáng tin sau khi kiểm nội dung và đối chiếu hành vi.**

## Đề và đáp án hiện hành

- [Đề Lesson 04 · tư duy rộng lần 2](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-29__lesson4-lan2.md)
- [Đáp án và rubric](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-29__lesson4-lan2__DAPAN.md)
- [Kiểm tra chất lượng](QUALITY_REVIEW_LESSON_04_2026_11_29.md)
