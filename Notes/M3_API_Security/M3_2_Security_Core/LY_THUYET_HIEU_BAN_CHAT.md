# M3-2 · Security Core — hiểu cổng bảo vệ của backend

> Bản đọc lý thuyết theo yêu cầu ngày 2026-11-23. Chia 4 lesson, không có bài tập hay đề thi. Ví dụ dùng shopcore để nối với MVC, Service, Repository bạn đã biết. Soạn tài liệu không đồng nghĩa đã thực hành hoặc pass module.

Bạn không cần thuộc thứ tự mọi filter. Cần hiểu **request mang bằng chứng gì, ai kiểm bằng chứng, quyền được lấy ở đâu, và request bị dừng trước hay sau Controller**.

Đọc theo thứ tự: Lesson 1 → 2 → 3 → 4. Mỗi lần đọc một lesson là đủ; các tên class là từ khóa để nhận diện khi xem code.

## Lesson 1 · Từ request đến người dùng đã được xác thực

### 1.1. Vì sao có Controller rồi vẫn cần Security?

MVC giúp chọn method, chuyển JSON thành DTO và gọi nghiệp vụ. Nó không tự bảo đảm người gọi được phép sửa sản phẩm.

Ví dụ `DELETE /api/products/10` đã có URL đúng, id đúng kiểu và Product tồn tại. Những điều đó vẫn chưa trả lời được:

- Người gọi là ai?
- Bằng chứng danh tính có hợp lệ không?
- Người đó có quyền xóa sản phẩm không?

Security bổ sung những câu trả lời này. **Authentication** là kiểm danh tính/bằng chứng. **Authorization** là quyết định cho phép hành động. Người đã đăng nhập vẫn có thể bị từ chối.

Ví dụ: An đăng nhập đúng nhưng chỉ có quyền USER; xóa sản phẩm là chức năng ADMIN. Authentication thành công, authorization thất bại.

### 1.2. Security đứng ở đâu trong luồng bạn đã học?

```mermaid
flowchart TD
    A[HTTP request] --> B[Servlet filters và Spring Security]
    B --> C{Đủ điều kiện đi tiếp?}
    C -->|Không| D[Trả lỗi hoặc chuyển tới đăng nhập]
    C -->|Có| E[DispatcherServlet]
    E --> F[Mapping và binding DTO hoặc param]
    F --> G[Controller]
    G --> H[Service]
    H --> I[Repository]
```

Ý nghĩa của từng đoạn:

1. Container như Tomcat nhận HTTP và cho request đi qua filter chain.
2. Spring Security là một phần của lớp filter. Nó có thể kết thúc request trước MVC.
3. Nếu được đi tiếp, DispatcherServlet mới tổ chức xử lý Controller, binding và response như M1-2.
4. Service vẫn kiểm nghiệp vụ và quyền trên tài nguyên cụ thể khi cần. Qua cổng URL không có nghĩa mọi hành động phía sau đều hợp lệ.

Ở mức nhận diện code: `DelegatingFilterProxy` nối filter của container với bean Spring; `FilterChainProxy` chọn `SecurityFilterChain` phù hợp. Không cần tự viết các thành phần đó. [Kiến trúc servlet của Spring Security](https://docs.spring.io/spring-security/reference/servlet/architecture.html).

### 1.3. Sau khi xác thực, Spring nhớ người gọi bằng gì?

| Tên | Hiểu đơn giản |
|---|---|
| Credentials | Bằng chứng đem đi kiểm: mật khẩu, token… |
| Principal | Danh tính đã được hệ thống nhận diện |
| Authorities | Các quyền mà hệ thống gán cho danh tính |
| Authentication | Object mô tả yêu cầu xác thực hoặc kết quả đã xác thực |
| SecurityContext | Nơi chứa Authentication hiện hành |

Ví dụ minh họa: sau khi xác thực An, context có principal tương ứng local user 42 và authority `ROLE_USER`. Controller có thể lấy danh tính này; không cần tin một field `userId=42` do client tự khai.

Context không phải bảng `users`, không phải Entity để trả JSON, cũng không tự tồn tại vĩnh viễn. Session hoặc token quyết định cách khôi phục danh tính ở request sau. [Authentication architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html).

### Tài liệu / video cho Lesson 1

- Đọc hai nguồn Spring ở trên, xem sơ đồ trước rồi mới đọc tên class.
- Video tìm theo cụm `Spring Security filter chain authentication authorization explained`. Chọn video giải thích luồng, không cần chép project.

## Lesson 2 · User, Role và xác thực mật khẩu

### 2.1. User Entity khác UserDetails thế nào?

`User` là model dữ liệu nội bộ, có thể chứa id, email, passwordHash, trạng thái và quan hệ Role. `UserDetails` là dạng thông tin Spring Security biết sử dụng khi xác thực bằng username/password.

Bạn có thể chuyển User sang UserDetails hoặc cho model phù hợp triển khai interface. Điểm quan trọng là phân biệt **cách lưu dữ liệu** với **thông tin cung cấp cho bộ xác thực**. Response DTO gửi cho client chỉ lấy field được phép công khai, không lấy passwordHash.

`UserDetailsService` thường nhận username/email rồi tải thông tin user. Nó **không phải chính bộ phận so mật khẩu**.

### 2.2. Luồng kiểm mật khẩu thực sự

```text
Credentials từ request
→ AuthenticationManager nhận yêu cầu
→ AuthenticationProvider phù hợp xử lý
→ UserDetailsService tải user
→ PasswordEncoder kiểm raw password với hash đã lưu
→ kiểm điều kiện tài khoản theo cơ chế xác thực
→ thành công: Authentication chứa principal và authorities
```

Trong cơ chế username/password dựa trên DB, `DaoAuthenticationProvider` phối hợp UserDetailsService và PasswordEncoder. Token JWT ở module sau dùng bộ xác thực khác; không phải request nào cũng phải tải passwordHash. [DaoAuthenticationProvider](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html).

Nếu bạn tự xây `POST /auth/login`, Controller có thể nhận LoginRequest rồi chuyển yêu cầu cho cơ chế xác thực. Spring Security không tự đoán JSON login tùy ý của bạn. Ngược lại, với form login do framework cấu hình, filter có thể xử lý endpoint đăng nhập mà không cần Controller riêng.

### 2.3. BCrypt giải quyết việc gì?

Khi đăng ký, lưu kết quả password hashing thay cho mật khẩu gốc. Khi đăng nhập, gọi logic tương đương `matches(rawPassword, storedHash)`.

Không lấy hai lần `encode(password)` rồi so chuỗi: salt làm cùng mật khẩu có thể sinh hash khác nhau. Hash không có thao tác “giải mã để lấy mật khẩu”. BCrypt là thuật toán thích nghi về chi phí tính toán; hash không loại bỏ nhu cầu mật khẩu tốt, chống đoán và bảo vệ DB. Thuật toán/cost cụ thể tra khi triển khai. [Spring Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html).

HTTP Basic cũng không mã hóa mật khẩu: phần username/password chỉ được Base64. HTTPS bảo vệ đường truyền; hash bảo vệ cách lưu. Hai lớp xử lý hai rủi ro khác nhau.

### 2.4. Role không phải dữ liệu client được tự cấp

Ví dụ shopcore có USER và ADMIN. Client đăng ký có gửi `"role":"ADMIN"` thì server vẫn phải áp chính sách đăng ký của mình. Không map mọi field từ DTO vào User rồi tin chúng.

Quyền thường lấy từ DB hoặc từ claim đã được xác minh và được ứng dụng chấp nhận. Quyền không được hình thành chỉ vì frontend ẩn/hiện một nút.

Theo quy ước mặc định Spring, `hasRole("ADMIN")` tương ứng authority `ROLE_ADMIN`; `hasAuthority("product:write")` kiểm chuỗi authority cụ thể. Nếu lưu `ADMIN` nhưng kiểm `ROLE_ADMIN` mà không có mapping, user có thể bị từ chối dù bạn nghĩ đã gán quyền.

### Tài liệu / video cho Lesson 2

- [Spring Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html): hiểu encode/matches, không thuộc chuỗi hash.
- [OWASP Authentication](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html): TLS, chống đoán mật khẩu và thông báo lỗi đăng nhập.
- Video tìm `DaoAuthenticationProvider UserDetailsService PasswordEncoder flow`.

## Lesson 3 · Luật truy cập và lỗi bị bắt ở đâu

### 3.1. Một chính sách đọc bằng lời

Giả sử thiết kế API như sau:

| Request | Chính sách minh họa |
|---|---|
| GET `/api/products/**` | Cho phép đọc công khai |
| POST `/api/products` | Cần ADMIN |
| DELETE `/api/products/**` | Cần ADMIN |
| `/api/me` | Cần danh tính đã xác thực |
| Những request khác | Từ chối nếu chưa có chính sách cho phép |

URL và HTTP method cùng quan trọng: cho GET công khai không có nghĩa POST cùng URL cũng công khai.

Trong một chain, quy tắc authorization được xét theo thứ tự và dùng rule khớp đầu tiên. Nếu có nhiều SecurityFilterChain, framework chọn chain khớp đầu tiên, không cộng mọi chain lại. Phải có phạm vi/fallback rõ để tránh URL rơi ngoài bảo vệ. `permitAll` cho phép ở bước authorization; nó không xóa những filter còn lại, nên CSRF hoặc credential sai vẫn có thể gây lỗi. [Request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html).

### 3.2. Đừng suy luận tất cả lỗi từ một mã HTTP

Với **API được cấu hình trả lỗi JSON**, không xét lỗi định dạng giao thức khác:

| Tình huống | Ý nghĩa thường gặp | Nơi xử lý |
|---|---|---|
| Chưa có/không có credential hợp lệ để vào API bảo vệ | 401 | AuthenticationEntryPoint hoặc handler xác thực tương ứng |
| Đã xác thực, thiếu quyền | 403 | AccessDeniedHandler ở lớp Security |
| CSRF token thiếu/sai | Thường 403 | Bộ phận bảo vệ CSRF |
| JSON hỏng hoặc DTO không hợp lệ | Thường 400 | MVC và exception handling của MVC |
| Product không tồn tại | 404 theo contract app | Service/AppException → MVC advice |
| SKU trùng | 409 theo contract app | Service/AppException → MVC advice |

Với browser form login, entry point có thể **redirect tới trang login** thay vì trả JSON 401. Bảng là chính sách API của ví dụ, không phải mọi app Spring đều trả cùng response mặc định.

`@RestControllerAdvice` nằm ở cơ chế exception resolution của MVC. Không mặc định bắt lỗi phát sinh trước DispatcherServlet trong filter. Muốn response lỗi Security có cùng `code/message` với AppException, cấu hình handler Security ghi đúng contract; vẫn giữ HTTP status thật, không trả 200 chỉ vì body có code lỗi.

### 3.3. Quyền ở URL chưa đủ cho quyền sở hữu

An có ROLE_USER và gọi `/api/orders/99`. Rule URL cho USER đi qua, nhưng order 99 thuộc Bình. Service cần kiểm owner hoặc truy vấn theo cả orderId và danh tính hiện tại.

`@PreAuthorize` có thể đặt luật ở method khi đã bật method security. Nó không tự biết owner nếu biểu thức/logic không kiểm. Cần đi qua cơ chế proxy Spring để advice hoạt động; đừng hiểu annotation là thứ tự động bảo vệ mọi lời gọi Java. [Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html).

### Tài liệu / video cho Lesson 3

- Đọc Request authorization và Method Security ở trên để hiểu hai vị trí kiểm quyền.
- Video tìm `Spring Security AuthenticationEntryPoint AccessDeniedHandler 401 403`.

## Lesson 4 · Session, stateless, CSRF và CORS

### 4.1. Request sau biết bạn là ai bằng cách nào?

**Session:** đăng nhập thành công → server giữ trạng thái xác thực → browser nhận cookie session ID → request sau gửi cookie → server tìm lại trạng thái. Cookie thường chỉ là mã định danh session, không phải toàn bộ User.

**Bearer stateless:** client gửi access token trên mỗi request → backend kiểm token rồi dựng Authentication cho request đó. Backend không cần lưu authentication trong HttpSession. Nhưng vẫn có thể có DB user, refresh token, denylist hoặc bộ đếm; stateless không có nghĩa “server không lưu gì”.

Không có lựa chọn luôn tốt hơn: session thuận tiện cho browser app; Bearer phù hợp nhiều API/client. Tập trung xem credential được lưu ở đâu, gửi bằng cách nào và thu hồi ra sao.

### 4.2. CSRF: browser có tự mang credential đi không?

Hình dung An đã đăng nhập shopcore bằng cookie. An mở trang độc hại; trang đó tìm cách làm browser gửi request đổi dữ liệu tới shopcore. Trong những điều kiện cookie được gửi, server có thể nhận cookie hợp lệ dù An không chủ động bấm trên giao diện shopcore.

CSRF token giúp phân biệt request có bằng chứng từ luồng hợp lệ của ứng dụng. SameSite và kiểm origin có thể hỗ trợ theo thiết kế. Đừng dùng GET để thay đổi dữ liệu.

Với API **chỉ nhận Bearer header do client chủ động gắn**, không nhận cookie/Basic làm xác thực thay thế, có thể cân nhắc tắt CSRF cho phạm vi API đó. JWT nằm trong cookie vẫn cần đánh giá CSRF; STATELESS cũng không tự loại rủi ro. [Spring CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html).

### 4.3. CORS: browser có cho frontend đọc response không?

Frontend `http://localhost:3000` và backend `http://localhost:8080` khác origin vì khác port. Browser áp CORS cho request JavaScript khác origin; backend phải cho phép origin/method/header phù hợp.

Preflight là request OPTIONS browser có thể gửi để hỏi trước. Nó thường không mang credential xác thực, nên cần được xử lý phù hợp trước bước yêu cầu login. Chỉ cho OPTIONS đi qua mà không trả CORS headers đúng vẫn chưa đủ. Curl/Postman không áp chính sách browser như vậy. [Spring CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html).

CORS không chứng minh người gọi là ai, không ngăn một chương trình ngoài browser gọi API, và không thay authorization. Với credentialed CORS, dùng origin allowlist cụ thể thay vì wildcard.

### 4.4. Cách đọc một lỗi mà không tắt hết bảo vệ

Ví dụ POST bị 403: trước hết phân biệt request đã tới Controller chưa. Nếu chưa, xem rule method/path, principal/authorities, CSRF và preflight. Nếu đã tới Service, xem quyền sở hữu và nghiệp vụ. Không cần học thuộc log của mọi filter để có cách phân tích này.

Nếu cookie/token bị lộ, kẻ khác có thể dùng credential đó. HttpOnly hạn chế JavaScript đọc cookie nhưng không chữa mọi XSS; HTTPS, bảo vệ frontend và quản lý credential vẫn cần thiết.

### Tài liệu / video cho Lesson 4

- Đọc hai nguồn Spring CSRF/CORS ở trên theo câu hỏi “browser tự gửi gì?”.
- Video tìm `session stateless CSRF CORS difference Spring Security`.

## Nối sang JWT và AI Engineering

Security Core là bộ khung kiểm danh tính và quyền. JWT là một loại bằng chứng có thể đưa vào bộ khung ấy; OAuth2/OIDC là cách ứng dụng phối hợp với nhà cung cấp danh tính/quyền.

Trong API AI, user có token hợp lệ vẫn không được tự chọn tenant khác hoặc đọc tài liệu của người khác. Giới hạn quota, chi phí và quyền tài liệu là chính sách bổ sung; một lệnh gọi LLM không thay thế các quyết định backend đó.

Đọc tiếp: [M3-3 · JWT — bản lý thuyết](../M3_3_JWT/LY_THUYET_HIEU_BAN_CHAT.md).
