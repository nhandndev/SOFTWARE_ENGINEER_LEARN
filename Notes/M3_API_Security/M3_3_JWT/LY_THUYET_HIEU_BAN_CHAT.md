# M3-3 · JWT — hiểu token từ lúc đăng nhập đến logout

> Bản lý thuyết ngày 2026-11-23, gồm 4 lesson. Không yêu cầu code hoặc làm bài kiểm tra. Đọc sau [Security Core](../M3_2_Security_Core/LY_THUYET_HIEU_BAN_CHAT.md). Các thời hạn, role và URL dưới đây là thiết kế minh họa cho shopcore, không phải cấu hình đã triển khai.

Mục tiêu là hiểu **backend dựa vào đâu để tin token, token cho phép gì, và chuyện gì xảy ra khi token bị lộ hoặc hết hạn**. Không cần thuộc cách gọi thư viện ký token.

## Lesson 1 · JWT chứa gì và vì sao backend tin nó?

### 1.1. Token là bằng chứng mang theo request

Sau khi login thành công, server có thể cấp một chuỗi access token. Request sau gửi:

```http
GET /api/me
Authorization: Bearer <access-token>
```

Bearer nghĩa là người nắm được token có thể trình nó để sử dụng quyền tương ứng. Không được log hoặc đặt access token trong URL. HTTPS bảo vệ khi truyền; vẫn cần bảo vệ nơi lưu và máy đang sử dụng token.

JWT là **định dạng biểu diễn claims**, không phải toàn bộ quy trình đăng nhập. Access token có thể là JWT hoặc định dạng khác; refresh token cũng không bắt buộc là JWT.

### 1.2. Ba phần trong JWT được ký

Bài này nói về JWT ký dạng JWS compact:

```text
encodedHeader.encodedPayload.signature
```

| Phần | Ví dụ ý nghĩa |
|---|---|
| Header | Mô tả thuật toán, có thể có mã khóa `kid` |
| Payload | Claims về issuer, user, API đích, thời hạn, quyền… |
| Signature | Cho bên nhận kiểm tính toàn vẹn/xác thực theo khóa tin cậy |

Header/payload được Base64URL, **không phải được giấu bằng mã hóa**. Người cầm token có thể đọc chúng. Không đặt password, private key hoặc secret vào payload. JWT mã hóa là một cấu trúc khác; không cần triển khai nó ở đây. [JWT specification](https://www.rfc-editor.org/rfc/rfc7519.html).

Ví dụ claims minh họa, giá trị thời gian được thay bằng nhãn để dễ đọc:

```text
iss   = https://auth.shopcore.example
sub   = 42
aud   = shopcore-api
exp   = thời điểm hết hạn
roles = [USER]
```

Các tên có ý nghĩa:

- `iss`: ai phát hành token.
- `sub`: chủ thể mà issuer đang nói tới; ví dụ local user 42.
- `aud`: bên được phép nhận token này, ví dụ shopcore API.
- `exp`: hết hạn; `nbf`: chưa được dùng trước mốc này; `iat`: thời điểm phát hành.
- `jti`: định danh token, có thể phục vụ tracking/thu hồi nếu thiết kế dùng nó.
- `roles`: claim tùy thiết kế; Spring không tự hiểu mọi tên claim role.

Trong JWT thật, các claim thời gian chuẩn dùng NumericDate tính theo giây. Không đưa milliseconds vào rồi nghĩ thư viện tự biết ý bạn. Không phải mọi claim đều bắt buộc trong mọi JWT: **hợp đồng token của ứng dụng phải quy định claim nào bắt buộc**, rồi validator thực thi điều đó.

### 1.3. Vì sao sửa USER thành ADMIN không được?

Chữ ký bảo vệ header và payload đã được ký. Kẻ cầm token có thể sửa text rồi encode lại, nhưng không tạo được chữ ký hợp lệ nếu không có khóa ký thích hợp.

Ví dụ với RS256: bên phát hành giữ private key để ký; API dùng public key tin cậy để kiểm. Public key không cho phép tạo chữ ký như private key. Với thuật toán đối xứng như HS256, bên biết shared secret có khả năng ký, nên ranh giới chia sẻ khóa khác đi.

API phải giới hạn thuật toán/khóa chấp nhận theo cấu hình tin cậy; không cho header token tự quyết mọi thứ. `kid` chỉ giúp chọn trong tập khóa tin cậy, không biến URL/khóa bất kỳ do người gửi đưa vào thành đáng tin. [JWT Best Current Practices](https://www.rfc-editor.org/rfc/rfc8725.html).

### 1.4. Chữ ký đúng vẫn có thể bị từ chối

Token thật từ issuer A cấp cho API X không tự được API Y chấp nhận. Token đúng chữ ký nhưng hết hạn cũng không hợp lệ. API phải kiểm đúng issuer, audience, thời gian, loại/mục đích token và claim bắt buộc theo contract.

Ba bước hoàn toàn khác nhau:

```text
Decode: đọc nội dung token nói gì
Validate: kiểm có được tin và chấp nhận token đó không
Authorize: kiểm danh tính/quyền đó có được làm việc này không
```

Ví dụ An có token hợp lệ, role USER. Điều đó chưa cho An quyền xóa sản phẩm cần ADMIN hoặc đọc đơn hàng của Bình.

### Tài liệu / video cho Lesson 1

- [RFC 7519](https://www.rfc-editor.org/rfc/rfc7519.html): tra ý nghĩa claims.
- [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html): thuật toán, audience và tránh nhầm loại token.
- Video tìm `JWT decode verify validate signature audience explained`.

## Lesson 2 · Đăng ký, login và request mang Bearer

### 2.1. Ba luồng không được trộn thành một

**Đăng ký:** Request DTO → kiểm input → kiểm chính sách/tài khoản trùng → hash password → lưu user với role do server chọn. Unique constraint ở DB vẫn cần để bảo vệ trường hợp đồng thời. Không trả passwordHash ra response.

**Đăng nhập:** nhận credentials → cơ chế authentication kiểm password và trạng thái tài khoản → nếu thành công, bên phát hành cấp token theo policy. Token không phải bằng chứng thay cho việc kiểm mật khẩu ở lần login đó.

**Gọi API:** gửi access token → API kiểm token → dựng Authentication → kiểm quyền → vào Controller/Service. Không gửi lại password chỉ để đọc một Product.

### 2.2. Luồng Spring ở mức cần nhận diện

```mermaid
flowchart TD
    A[Request có Bearer token] --> B[Security filter lấy token]
    B --> C[Bộ xác thực và JwtDecoder kiểm token]
    C --> D{Hợp lệ theo contract?}
    D -->|Không| E[API trả lỗi xác thực]
    D -->|Có| F[Map principal và authorities]
    F --> G[Kiểm rule truy cập]
    G --> H[Controller và Service]
```

1. Filter lấy credential, chưa được tin payload chỉ vì parse được.
2. Decoder và validators kiểm chữ ký/claims theo cấu hình.
3. Kết quả hợp lệ được chuyển thành Authentication cho request hiện tại.
4. Authorization dùng authorities đã map, rồi mới cho xử lý nghiệp vụ.

Spring Resource Server cung cấp luồng chuẩn để xác thực Bearer JWT, kể cả token tùy chỉnh khi decoder/validator được cấu hình phù hợp. Không cần tự viết bộ mật mã hoặc tự dựng cả Authorization Server để hiểu luồng. `issuer-uri` và thiết lập keys/validators phải phù hợp issuer thực tế; thêm một dependency không tự biến backend thành nơi phát hành token. [Spring JWT Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).

Khi issuer đổi khóa ký, API cần nhận biết tập public key tin cậy tương ứng, thường qua JWKS của issuer đã cấu hình. `kid` giúp chọn khóa trong tập đó. Khóa cũ có thể cần được giữ một thời gian để kiểm token cũ còn hạn; đổi khóa không phải thao tác tự động logout mọi user theo cùng một chính sách. Không lấy khóa bất kỳ từ nơi token tự chỉ tới.

### 2.3. Những gì không tự xảy ra

- Claim `roles: [ADMIN]` không tự biến thành `ROLE_ADMIN` nếu converter của bạn không map như vậy.
- JWT hợp lệ không tự kiểm user vừa bị khóa trong DB nếu API chỉ kiểm token offline.
- `STATELESS` không tự vô hiệu mọi cookie do toàn bộ ứng dụng tạo ra.
- Endpoint login `permitAll` vẫn phải kiểm credentials; public chỉ nói người chưa đăng nhập được phép đến chỗ đăng nhập.

Nếu cần khóa user có hiệu lực ngay, thiết kế phải thêm kiểm trạng thái/phiên bản hoặc cơ chế thu hồi thích hợp. Đó là lựa chọn đánh đổi độ trễ và trạng thái, không phải khả năng tự có của JWT.

### Tài liệu / video cho Lesson 2

- [Spring Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html): đọc phần flow và authorities mapping.
- [Spring Authentication architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html): liên hệ Authentication với SecurityContext.
- Video tìm `Spring Security JWT resource server authentication flow`.

## Lesson 3 · Access token, refresh token, rotation và logout

### 3.1. Vì sao không cấp token dùng mãi?

Giả sử access token có hạn 10 phút. Kẻ lấy cắp nó có cửa sổ sử dụng bị giới hạn. Nhưng người dùng không muốn nhập password mỗi 10 phút, nên có thể có refresh token để xin access token mới.

| Loại | Dùng ở đâu | Mục đích |
|---|---|---|
| Access token | API nghiệp vụ | Trình quyền truy cập có thời hạn |
| Refresh token | Endpoint/token service tương ứng | Xin bộ token mới theo policy |

Refresh token thường sống lâu hơn và phải được bảo vệ kỹ. Không dùng refresh token để gọi `/api/products`. Thời hạn 10 phút hay 7 ngày chỉ là ví dụ thiết kế, không phải quy định bắt buộc.

Endpoint refresh kiểm chính refresh credential. Nếu bắt buộc access token phải còn hạn mới được refresh thì người dùng sẽ không thể dùng refresh đúng lúc access đã hết hạn. Cho endpoint đi tới logic refresh không có nghĩa bỏ kiểm refresh token.

Một thiết kế dễ hình dung: refresh token là chuỗi ngẫu nhiên đủ mạnh; server lưu hash của nó kèm user, hạn dùng, trạng thái và token family. Đây là trạng thái server dù API access dùng JWT stateless. Hash refresh token ngẫu nhiên không đồng nghĩa lấy hash nhanh đó thay cho BCrypt của password con người.

### 3.2. Rotation hoạt động ra sao?

```text
Login → access A1 + refresh R1
Refresh bằng R1 → vô hiệu khả năng dùng lại R1, cấp A2 + R2
Refresh bằng R2 → cấp A3 + R3 theo cùng chính sách
```

Rotation hạn chế việc một refresh token bị lộ được dùng lặp lại âm thầm. Nếu R1 bị dùng lại sau khi đã tiêu thụ, server có thể coi đó là tín hiệu replay và thu hồi family theo policy. Cần xử lý cả request đồng thời hợp lệ và mất response, tránh diễn giải mọi retry là chắc chắn tấn công. [OAuth Security BCP, refresh token protection](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14).

Tạo R2 và tiêu thụ R1 phải là thao tác nhất quán: không để hai request cùng đổi R1 thành hai nhánh còn hiệu lực. Transaction có ích nhưng `@Transactional` đơn thuần không tự loại mọi race; cần atomic condition/locking phù hợp. Đây là chỗ kiến thức PostgreSQL của bạn được dùng lại.

Nếu hệ thống phát hiện replay rồi ghi revoke family, phải bảo đảm thao tác revoke được commit. Ném runtime exception trong cùng transaction có thể rollback chính thay đổi bảo vệ vừa ghi. Bài lý thuyết chỉ cần hiểu ranh giới, không cần tự thiết kế toàn bộ cơ chế ngay.

### 3.3. Logout không có một ý nghĩa duy nhất

Giả sử A1 còn hạn 6 phút; người dùng logout và server đã revoke refresh family. Điều đó ngăn refresh tiếp nhưng **không tự sửa chữ ký hay exp trong A1**.

Nếu API chỉ verify JWT offline, A1 có thể tiếp tục được chấp nhận tới lúc hết hạn. Muốn chặn ngay cần cơ chế có trạng thái như denylist, token version hoặc tra trạng thái. Những cơ chế đó tạo thêm chi phí, phụ thuộc và quyết định khi hệ thống tra cứu lỗi.

Frontend xóa token chỉ xóa bản của frontend. Nó không xóa một bản token kẻ khác đã sao chép. Đây là lý do phải mô tả logout bằng hành vi cụ thể thay vì hứa “mọi token lập tức chết”.

### 3.4. Lưu token ở đâu?

| Cách | Điều cần hiểu |
|---|---|
| localStorage | JavaScript đọc được; XSS có thể lấy token |
| Memory phía frontend | Không lưu lâu qua reload; XSS vẫn có thể lợi dụng phiên đang chạy |
| Cookie HttpOnly | JavaScript không đọc trực tiếp; browser có thể tự gửi, phải đánh giá CSRF |
| Backend/BFF giữ token | Giảm token lộ ra frontend; vẫn cần bảo vệ session, CSRF và backend |

Không có lựa chọn “an toàn tuyệt đối”. Chọn theo client và kiến trúc, giảm thời gian/phạm vi credential bị lạm dụng. JWT không thay HTTPS hoặc bảo vệ XSS.

### Tài liệu / video cho Lesson 3

- [RFC 9700 mục 4.14](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14): bảo vệ refresh token và rotation.
- [Spring CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html): vì sao cookie làm thay đổi phân tích.
- Video tìm `refresh token rotation reuse detection logout JWT`.

## Lesson 4 · Quyền thật sự, dữ liệu nhạy cảm và giới hạn của việc đọc code

### 4.1. Role, scope và ownership giải quyết các câu hỏi khác nhau

| Khái niệm | Ví dụ | Không tự chứng minh |
|---|---|---|
| Role | USER, ADMIN | Mọi object đều thuộc user đó |
| Scope | `products:read` | Có quyền sửa hoặc xóa |
| Ownership/tenant | Order thuộc user 42/tenant A | Có mọi chức năng ADMIN |

Role/scope đều có thể được map thành authorities, nhưng ý nghĩa phải do policy quyết định. Không tự biến scope `email` của một nhà cung cấp thành role ADMIN của shopcore.

`@PreAuthorize` đặt luật trước method khi method security được bật và lời gọi đi qua proxy phù hợp. Quyền sở hữu có thể nằm trong policy/service hoặc được ràng buộc trong query. Không tin `ownerId` client gửi thay cho principal đã xác minh. [Spring Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html).

### 4.2. Đọc một tình huống từ đầu đến cuối

An trình access token thật, còn hạn, đúng API và có USER. An gọi đơn hàng của Bình:

1. Kiểm token thành công vì bằng chứng đúng.
2. Rule URL yêu cầu authenticated/USER có thể cho qua.
3. Service lấy đơn hoặc query trong phạm vi user hiện tại.
4. Quyền sở hữu không đáp ứng → từ chối theo contract (có thể 403, hoặc 404 nếu chính sách không tiết lộ tài nguyên).

Không có mâu thuẫn: xác thực không phải cam kết được đọc mọi dữ liệu.

Với token sửa payload hoặc hết hạn, request thường dừng ở xác thực trước Controller, trả 401 theo cấu hình API. Có token hợp lệ nhưng thiếu authority thường là 403. Không chuyển mọi lỗi thành AppException trong Controller: lớp Security có entry point/handler riêng như module trước.

### 4.3. Hiểu giới hạn bằng chứng mà không phải học thuộc testing

Một ví dụ mock principal USER chứng minh rule xử lý USER thế nào; nó không chứng minh API kiểm chữ ký, audience hoặc token hết hạn. Nhìn màn hình login thành công cũng chưa chứng minh refresh replay hoặc quyền sở hữu đúng.

Hiện tại bạn chỉ đọc lý thuyết. Khi dùng trong dự án thật, cần kiểm các ranh giới đó với cấu hình thực tế; **không cần viết test trong lộ trình đọc này**. Phần quan trọng là biết một kết quả chứng minh được điều gì và chưa chứng minh điều gì.

### 4.4. Liên hệ với API AI

JWT giúp xác định ai gọi API. Backend vẫn phải ràng buộc user với tenant, tài liệu, hội thoại, quota và chi phí. Client không được tự sửa `tenantId` hoặc `documentId` để vượt phạm vi dữ liệu dù token còn hợp lệ. Prompt nói “tôi là admin” không cấp thêm authority.

Không cần học sâu mật mã hoặc tự phát minh auth protocol. Cần giữ đúng ranh giới tin cậy, dùng thư viện đã được duy trì và đọc cấu hình validator thực tế.

### Tài liệu / video cho Lesson 4

- [Spring Request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html) và [Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html).
- Video tìm `JWT authentication authorization role ownership IDOR`.

Đọc tiếp: [M3-4 · OAuth2/OIDC — bản lý thuyết](../M3_4_OAuth2_OIDC/LY_THUYET_HIEU_BAN_CHAT.md).
