# OAuth2 và OpenID Connect (OIDC) — từ từng khái niệm đến một lần đăng nhập thật

> Dành cho bạn đã làm Spring Security/JWT và từng tích hợp OAuth2, nhưng muốn hiểu rõ giao thức. Đây là một bài tổng hợp để đọc, không kèm bài tập. Ví dụ dùng backend shopcore và Google; không cần học lại toàn bộ Security/JWT.
>
> Soạn ngày 2026-11-23. “Đầy đủ” ở đây là đủ nền để hiểu và nhận diện thiết kế Backend/AI Engineering: ủy quyền, danh tính, code flow, token, kiểm chứng, tích hợp Spring và quyền nội bộ. Không phải bản chép tất cả đặc tả OAuth/OIDC hay hướng dẫn tự xây provider.

## Cách đọc theo nền của bạn

- **Phần 1–3:** phân biệt OAuth2/OIDC và các bên; đây là nền quan trọng nhất.
- **Phần 4–6:** theo một luồng cụ thể, đọc ý nghĩa từng request và tham số.
- **Phần 7–9:** kiểm chứng token và nối vào Spring/tài khoản nội bộ.
- **Phần 10–13:** refresh, logout, lỗi, tình huống sử dụng và bảng tra nhanh.

Không cần thuộc endpoint hay tên filter. Khi đọc, luôn xác định **ai gửi, gửi cho ai, đang trình bằng chứng gì và bên nhận được phép kết luận điều gì**.

## 1. Bắt đầu bằng hai nhu cầu khác nhau

### 1.1. “Cho app đọc lịch của tôi”

Giả sử bạn dùng một trợ lý AI và muốn nó đọc Google Calendar để giúp sắp lịch.

Bạn không muốn đưa mật khẩu Google cho trợ lý. Bạn muốn Google cho ứng dụng một quyền có giới hạn: chẳng hạn chỉ đọc lịch, có thể thu hồi, không phải quyền đọc Gmail hay đổi mật khẩu.

OAuth2 cung cấp khung để cấp quyền truy cập như vậy. Kết quả thường có **access token**: ứng dụng trình token này với API được bảo vệ để thực hiện việc được cho phép. Quyền được cấp có thể hẹp hơn quyền đã xin; app phải sử dụng kết quả thực tế. [OAuth2 framework](https://www.rfc-editor.org/rfc/rfc6749.html).

Trong ví dụ này, điều app cần là **quyền truy cập Calendar**, không chỉ tên/email của bạn.

### 1.2. “Cho tôi đăng nhập bằng Google”

Shopcore lại có nhu cầu khác: biết người đang đăng nhập là danh tính nào bên Google, rồi tìm local user tương ứng.

Chỉ nhận một access token chưa đủ mô tả một giao thức đăng nhập chuẩn: token được cấp cho tài nguyên nào, app nào nhận, thông tin danh tính được kiểm ra sao? OAuth2 thuần không định nghĩa đầy đủ những điều này cho mọi provider.

**OIDC thêm lớp danh tính chuẩn hóa lên OAuth2.** Nó định nghĩa ID token và cách client xác minh kết quả xác thực; có thể cung cấp thêm thông tin hồ sơ qua UserInfo. [OpenID Connect Core](https://openid.net/specs/openid-connect-core-1_0.html).

Vậy một ứng dụng có thể cần:

- Chỉ đăng nhập bằng Google: dùng OIDC, xin scope danh tính tối thiểu.
- Chỉ xin quyền sử dụng một dịch vụ: OAuth2 theo loại client/nhu cầu đó.
- Cả đăng nhập lẫn đọc Calendar: phối hợp OIDC với các scope API cần thiết.

### 1.3. “OAuth2 là authorization, OIDC là authentication” hiểu cho đúng

Đây là phân biệt mục tiêu giao thức, không có nghĩa OAuth2 không bao giờ có màn hình login. Authorization server thường phải biết người dùng là ai để xử lý việc cấp quyền. Nhưng **việc provider đã xác thực user ở bên trong** khác với **việc client nhận được bằng chứng danh tính theo một hợp đồng đăng nhập chuẩn**.

OIDC chuẩn hóa phần thứ hai. Vì vậy bạn từng bấm “Login with Google” qua thư viện có tên OAuth2 nhưng thực tế có thể đã dùng OIDC bên dưới.

## 2. Ai đang nói chuyện với ai?

Trong bài, backend shopcore bắt đầu và xử lý Google Login; browser theo redirect.

| Thuật ngữ | Ví dụ | Công việc |
|---|---|---|
| Resource owner | Bạn | Người có quyền cấp truy cập tài nguyên tương ứng |
| Client | Backend shopcore | Ứng dụng xin quyền/token |
| Authorization server | Google | Xử lý authorization và cấp token |
| Resource server | Google Calendar API hoặc API Google tương ứng | Nhận access token, kiểm quyền và phục vụ tài nguyên |
| OpenID Provider (OP) | Google trong quan hệ OIDC | Xác thực user và phát hành thông tin danh tính theo OIDC |
| Relying Party (RP) | Shopcore trong quan hệ OIDC | Dựa vào provider đã tin cậy để xác minh danh tính |

OAuth2 có bốn vai trò đầu; OP/RP là cách gọi trong ngữ cảnh OIDC. [Vai trò OAuth2](https://www.rfc-editor.org/rfc/rfc6749.html#section-1.1).

**Client không mặc định có nghĩa là frontend.** Trong kiến trúc của bài, backend là OAuth client. Trong SPA tự thực hiện flow, SPA có thể là client. Phải nhìn ai bắt đầu protocol và nhận/đổi token.

Một backend cũng có thể là resource server khi nhận token để bảo vệ API của chính nó. Cùng một chương trình có thể có nhiều vai trò trong những quan hệ khác nhau.

### Confidential client và public client

- Backend có thể bảo vệ client credential phía server: thường là confidential client.
- SPA/mobile không giữ được một secret nhúng trong mã/phần mềm khỏi người dùng: là public client trong thiết kế thông thường.

`client_id` nhận diện **ứng dụng**, không nhận diện user và không phải secret. `client_secret` là credential của ứng dụng ở mô hình phù hợp; không phải password Google của user. Secret đặt trong frontend không còn đáp ứng giả định bí mật của confidential client.

## 3. Các loại “vé” trong hệ thống

| Thành phần | Ai nhận/dùng? | Cho phép kết luận gì? |
|---|---|---|
| Authorization code | OAuth client đổi tại token endpoint | Có thể tiếp tục trao đổi theo flow đã ràng buộc; chưa phải quyền gọi API |
| Access token | Resource server đích | Quyền truy cập được chấp nhận theo policy của API |
| Refresh token | Authorization server/token endpoint | Xin token mới theo quyền và thời hạn được cấp |
| ID token | OIDC client/RP | Thông tin về lần xác thực và danh tính đã được issuer phát hành cho client |
| Local session/JWT | Shopcore và client của shopcore theo thiết kế | Phiên/danh tính/quyền nội bộ của shopcore |

### 3.1. JWT nằm ở đâu?

JWT là định dạng, không phải tên của toàn bộ OAuth2. ID token trong OIDC là JWT; access token có thể là JWT hoặc một chuỗi opaque mà client không tự đọc được.

Client không được yêu cầu mọi provider access token phải có ba đoạn rồi tự parse userId. Nó cần dùng token đúng hợp đồng của resource server. Bearer token đặc biệt cần tránh lộ: người cầm nó có thể sử dụng quyền tương ứng mà không cần trình private key riêng trong mô hình Bearer thông thường. [Bearer Token Usage](https://www.rfc-editor.org/rfc/rfc6750.html).

Một endpoint local nhận username/password rồi trả JWT không tự có nghĩa là đã triển khai OAuth2. Muốn gọi là OAuth2 cần đúng giao thức/flow và hợp đồng liên quan, không chỉ giống định dạng token.

### 3.2. ID token và access token không thay thế nhau

Ví dụ shopcore nhận ID token Google với audience là Google client ID của shopcore. Shopcore dùng nó để xác minh danh tính ở luồng login.

Nếu muốn gọi Calendar, nó dùng **access token phù hợp cho Google API**, không dùng ID token. Nếu muốn frontend gọi API shopcore, phải có thiết kế mà API shopcore chấp nhận: local session, local token, hoặc access token của issuer được cấu hình cho chính API đó.

Google token không tự được API shopcore chấp nhận chỉ vì “Google đáng tin”. Bên nhận còn cần đúng audience, mục đích và chính sách.

## 4. Authorization Code Flow: xem toàn bộ trước khi tách bước

Ta dùng backend confidential client và minh họa thêm PKCE. Các giá trị dưới đây là nhãn giả, không phải credential thật hay script hoàn chỉnh.

```mermaid
sequenceDiagram
    participant U as Browser
    participant S as Backend shopcore
    participant G as Google authorization server
    participant R as Google API
    U->>S: 1. Bắt đầu Google Login
    S-->>U: 2. Redirect tới Google
    U->>G: 3. Authorization request
    G-->>U: 4. Redirect về callback với code/state
    U->>S: 5. Callback
    S->>G: 6. Đổi code ở token endpoint
    G-->>S: 7. Access token + ID token nếu OIDC
    S->>S: 8. Xác minh danh tính và map local user
    S-->>U: 9. Hoàn tất local login
    opt Có nhu cầu gọi Google API và đủ scope
        S->>R: 10. Gọi API bằng Google access token
        R-->>S: Dữ liệu được phép truy cập
    end
```

Có hai đường giao tiếp cần tách:

- **Đường qua browser:** redirect đi đến provider rồi quay lại callback.
- **Đường backend → provider:** đổi code và nhận token qua kết nối HTTPS trực tiếp.

Ở flow này, token response không bắt buộc phải đưa qua URL/browser. Browser mang code về callback; backend mới thực hiện trao đổi. Code vẫn là dữ liệu nhạy cảm cần bảo vệ, không phải vì chưa là access token mà được log tùy ý.

### Bước 1 — ứng dụng ghi nhớ lần bắt đầu

Backend chuẩn bị các giá trị ràng buộc với lần login: ví dụ state, nonce và PKCE verifier. Nó lưu trạng thái cần thiết bằng cơ chế phù hợp để callback sau đó có cái đối chiếu.

Bạn có thể hiểu đây là “hồ sơ của lần đăng nhập đang chờ hoàn tất”. Nó chưa phải phiên của một user đã xác thực.

### Bước 2 — chuyển browser tới authorization endpoint

Authorization request minh họa:

```text
response_type=code
client_id=shopcore-google-client-id
redirect_uri=https://shopcore.example/login/oauth2/code/google
scope=openid profile email
state=random-state-for-this-login
nonce=random-nonce-for-this-login
code_challenge=challenge-derived-from-verifier
code_challenge_method=S256
```

Ý nghĩa:

- `response_type=code`: muốn nhận authorization code ở phản hồi thành công.
- `redirect_uri`: callback ứng dụng đã đăng ký, không phải một URL tùy ý người dùng đưa vào.
- `scope`: quyền/thông tin ứng dụng xin. `openid` đánh dấu yêu cầu OIDC.
- State/nonce/challenge: các ràng buộc bảo vệ, giải thích ở phần 6.

Đây là cách viết dễ đọc; request thật cần mã hóa URL đúng, các scope thường được phân tách bằng khoảng trắng trước khi encode.

### Bước 3 — Google xác thực user và xử lý cấp quyền

Google xử lý danh tính trên miền của Google. Shopcore không nhận password Google. Nếu user đã có phiên provider và quyền thích hợp, có thể không thấy lại mọi màn hình. **Đăng nhập tại provider và consent cấp quyền là hai việc khác nhau**, dù giao diện có thể nối chúng thành một luồng.

### Bước 4 — browser quay về callback

Phản hồi thành công có dạng minh họa:

```text
https://shopcore.example/login/oauth2/code/google?code=short-lived-code&state=returned-state
```

Backend phải gắn phản hồi này với lần authorization đã bắt đầu, không chỉ thấy có `code` là tiếp tục tin. User cũng có thể từ chối và callback chứa thông tin lỗi thay cho code.

### Bước 5 — backend đổi code lấy token

Backend gửi yêu cầu tới token endpoint với `grant_type=authorization_code`, code, redirect URI tương ứng và thông tin client/PKCE theo flow. Phương thức client authentication cụ thể theo registration/provider; không tự giả định lúc nào cũng gửi secret trong body.

Authorization server kiểm các điều kiện rồi mới cấp token. Code có thời hạn ngắn, dùng một lần và được ràng buộc với client/flow; không phải một “token tạm” dùng để gọi Product API. Với OIDC code flow, phản hồi thành công có ID token bên cạnh access token; refresh token không được mặc định coi là luôn có.

### Bước 6 — ứng dụng kiểm kết quả rồi đăng nhập nội bộ

Shopcore xác minh OIDC, tìm local identity/user, kiểm trạng thái và lấy quyền nội bộ. Sau đó mới hoàn tất local authentication.

Nếu cần Google API, backend dùng access token cho API và scope tương ứng. Nếu chỉ cần đăng nhập, không có lý do tự xin thêm quyền Calendar/Gmail.

Luồng Google và các điều kiện provider cụ thể xem [Google OpenID Connect](https://developers.google.com/identity/openid-connect/openid-connect). Những bước trên giải thích một kiến trúc backend cụ thể; không suy ra mọi SPA hay provider đều có cùng cách lưu state hoặc chuyển token.

## 5. OIDC thực sự thêm gì?

OIDC chuẩn hóa yêu cầu danh tính qua scope `openid`, ID token, claims và quy tắc xác minh. Tùy nhu cầu có thể dùng UserInfo để lấy thêm claims; **không bắt buộc mọi lần login phải gọi UserInfo nếu thông tin đã đủ và thư viện/provider không cần bước đó**.

### 5.1. Đọc một ID token đã giải mã

```json
{
  "iss": "https://accounts.google.com",
  "sub": "provider-subject-123",
  "aud": "shopcore-google-client-id",
  "exp": 1800003600,
  "iat": 1800000000,
  "nonce": "random-nonce-for-this-login",
  "email": "an@example.com",
  "email_verified": true
}
```

Đây là payload minh họa, không phải token thật được ký. `iss/sub` xác định danh tính bên provider; `aud` là client nhận ID token; thời gian và nonce giúp kiểm điều kiện của kết quả. Email là claim hồ sơ, không phải role của shopcore.

### 5.2. Vì sao không chỉ gọi `/userinfo` bằng access token rồi dùng email?

Provider có thể có API hồ sơ riêng và OAuth2 login tùy biến vẫn có thể hoạt động theo hợp đồng riêng. Nhưng OIDC cung cấp hợp đồng danh tính chung để tránh mỗi app tự đoán ý nghĩa token/profile.

Khi dùng UserInfo trong OIDC, response phải thuộc cùng subject với ID token đã xác minh; không ghép profile của một subject khác vào phiên hiện tại. Không suy ra quyền local từ một field tên `role` tùy ý bên ngoài.

### 5.3. OIDC không tự tạo dữ liệu nội bộ cho bạn

OIDC không tự quyết username shopcore, role ADMIN, tenant, subscription hay quyền đọc order. Nó cung cấp danh tính đã xác minh; ứng dụng ánh xạ danh tính đó sang mô hình của mình.

Bạn đã biết User Entity/DTO: OIDC principal là đầu vào của bước mapping, không phải Entity mới tự nhiên được ghi vào DB và cũng không phải object nên trả nguyên cho frontend.

## 6. State, nonce và PKCE: hiểu bằng vấn đề chúng giải quyết

### 6.1. State — callback có thuộc lần login mình bắt đầu không?

Giả sử callback có code hợp lệ nhưng không thuộc lần đăng nhập mà browser/user này đã bắt đầu. Nếu ứng dụng nhận bừa, có thể hoàn tất login trong ngữ cảnh sai.

State là một giá trị khó đoán được gắn với lần bắt đầu; client đối chiếu state ở callback với trạng thái đáng tin đã lưu. Nó không chứng minh user là ai và không thay chữ ký ID token. Không chứa password/token thô trong state, không tin một `returnUrl` nhúng trong state nếu chưa kiểm chính sách redirect.

### 6.2. Nonce — ID token có gắn với yêu cầu danh tính tương ứng không?

Client gửi nonce trong yêu cầu OIDC. Khi được sử dụng, giá trị tương ứng phải xuất hiện và được kiểm trong ID token, giúp ràng buộc token với yêu cầu đó và giảm replay/nhầm ngữ cảnh.

Không chỉ đọc nonce có tồn tại: phải đối chiếu với giá trị mong đợi của chính flow. Nonce không thay state cho việc xử lý callback và không thay các kiểm chữ ký/issuer/audience.

### 6.3. PKCE — người lấy được code có đổi token được không?

Client tạo một `code_verifier` bí mật cho lần trao đổi. Khi bắt đầu, chỉ gửi challenge dẫn xuất từ verifier. Khi đổi code, gửi verifier; provider kiểm chúng khớp nhau.

Ví dụ minh họa: kẻ khác lấy riêng code trên đường callback nhưng không có verifier thì thiếu bằng chứng cần để đổi code trong flow đã ràng buộc PKCE. PKCE không bảo vệ mọi trường hợp, chẳng hạn thiết bị/client đã bị kiểm soát hoàn toàn.

Với S256, challenge được tạo từ SHA-256 của verifier rồi Base64URL theo quy tắc PKCE. Không cần tự viết thuật toán trong bài này; thư viện triển khai giao thức giúp bạn. [PKCE specification](https://www.rfc-editor.org/rfc/rfc7636.html).

| Giá trị | Bên nhận kiểm ở đâu? | Ràng buộc chính |
|---|---|---|
| State | Client ở callback | Phản hồi với yêu cầu đã bắt đầu |
| Nonce | Client khi xác minh ID token | ID token với yêu cầu OIDC |
| PKCE verifier | Authorization server ở token endpoint | Code với bên giữ verifier |
| Client secret | Authorization server theo phương thức client authentication | Credential của confidential client |

Chúng có tác dụng liên quan và có thể góp phần vào các biện pháp chống tấn công chồng lấp, nhưng không nên tự hoán đổi hoặc tắt tùy ý. Security BCP yêu cầu PKCE cho public client và khuyến nghị cho confidential client; các yêu cầu state/nonce cụ thể phụ thuộc flow và biện pháp ràng buộc đang dùng. Trong bài dùng chúng rõ ràng để dễ thấy từng ý nghĩa, không khẳng định mọi cấu hình Spring tự bật tất cả. [OAuth Security BCP](https://www.rfc-editor.org/rfc/rfc9700.html#section-2.1.1).

## 7. Backend dựa vào đâu để tin kết quả OIDC?

Bạn đã biết JWT signature. Với OIDC, phải đặt việc kiểm chữ ký vào **ngữ cảnh issuer, client và lần đăng nhập**.

| Điều kiểm | Câu hỏi nó trả lời |
|---|---|
| Issuer được chấp nhận | Có phải provider mình chủ động tin không? |
| Chữ ký và thuật toán/khóa tin cậy | Nội dung có được ký hợp lệ theo policy không? |
| Audience và quy tắc client liên quan | ID token có dành cho client này không? |
| Thời gian và điều kiện claims | Kết quả còn hợp lệ theo quy tắc flow/policy không? |
| Nonce khi flow sử dụng | Có khớp yêu cầu OIDC đang hoàn tất không? |
| Subject | Danh tính provider mà mình sẽ liên kết là gì? |

Quy tắc OIDC còn có chi tiết như `azp` trong những trường hợp audience tương ứng; dùng thư viện chuẩn để thực hiện kiểm chứng đúng flow. Không cần tự code lại toàn bộ đặc tả chỉ để hiểu bản chất. [OIDC ID token validation](https://openid.net/specs/openid-connect-core-1_0.html#IDTokenValidation).

### 7.1. Discovery và JWKS là gì?

Provider có thể công bố tài liệu discovery tại địa chỉ chuẩn tương ứng issuer, thường có hậu tố `/.well-known/openid-configuration`. Nó mô tả authorization endpoint, token endpoint, UserInfo, `jwks_uri` và khả năng được hỗ trợ.

JWKS là tập khóa công khai phục vụ kiểm chữ ký theo metadata tin cậy. Đây là cách thư viện biết nên gọi đâu và lấy khóa nào; không phải vì token có trường URL bất kỳ mà server sẽ tải khóa từ đó rồi tin. Issuer/metadata phải được cấu hình và kiểm nhất quán. [OIDC Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html).

Ví dụ suy luận: app cấu hình Google, nhưng nhận một JWT do một issuer lạ tự ký bằng khóa nó tự công bố. Chữ ký khớp khóa của kẻ gửi không tạo ra quan hệ tin cậy với shopcore.

### 7.2. HTTPS, redirect URI và token delivery vẫn quan trọng

Chữ ký đúng không bảo vệ việc token bị lấy cắp rồi được trình lại. HTTPS, giới hạn redirect URI, bảo vệ callback và không để token lọt vào URL/log là những phần khác của thiết kế.

Đừng nhận một `next=https://attacker.example` từ request rồi redirect mang credential tới đó. Callback provider và địa chỉ chuyển tiếp sau login là hai cấu hình khác nhau; cả hai phải được kiểm theo chính sách. [OWASP OAuth2 guidance](https://cheatsheetseries.owasp.org/cheatsheets/OAuth2_Cheat_Sheet.html).

## 8. Nối lại với Spring bạn từng dùng

### 8.1. Vì sao tên là `oauth2Login` nhưng lại có OIDC?

Spring hỗ trợ cả provider OAuth2 và OIDC trong tính năng OAuth2 Login. Với registration/provider phù hợp và scope `openid`, luồng sử dụng phần OIDC tương ứng. Vì vậy bạn có thể đã dùng OIDC mà không gọi tên nó khi viết cấu hình. [Spring OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html).

Các thành phần cần nhận diện khi xem lại code:

| Tên | Hiểu theo nhiệm vụ |
|---|---|
| `ClientRegistration` | Client ID, provider, scopes, redirect và thông số đăng ký |
| Authorization request repository | Giữ thông tin cần nối lúc bắt đầu với callback |
| `OidcUser` | Principal và claims của OIDC theo mô hình Spring |
| `OidcUserService` | Điểm xử lý thông tin user OIDC, có thể delegate rồi bổ sung mapping local |
| Authorities mapping | Chuyển thông tin/quyền được chấp nhận sang authorities ứng dụng |
| Success/failure handler | Quyết định kết quả HTTP sau khi login thành công/thất bại |

Không cần nhớ các class để kể đúng một flow. Phân biệt bước protocol của framework với chính sách local do app bổ sung. [Spring Advanced OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/advanced.html).

### 8.2. Phân biệt ba chức năng Spring

| Cấu hình/chức năng | Đứng ở phía nào? | Giải quyết việc gì? |
|---|---|---|
| `oauth2Login` | Ứng dụng là OAuth/OIDC client | Cho user đăng nhập qua provider |
| OAuth2 Client support | Ứng dụng gọi API được bảo vệ | Quản lý authorized client/token và phối hợp HTTP client theo grant phù hợp |
| `oauth2ResourceServer` | API nhận Bearer token | Xác thực token gửi tới API |

Thêm OAuth2 Login không tự làm mọi endpoint thành Bearer API. Bật JWT Resource Server cũng không tự dựng Google Login hay nơi phát token. [Spring OAuth2 Client](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html), [Spring JWT Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).

### 8.3. Luồng filter và Controller

```text
Browser tới endpoint bắt đầu OAuth2 Login
→ Security khởi tạo authorization request và redirect
→ provider xử lý
→ browser tới callback
→ Security đối chiếu flow, đổi code và xác thực OIDC
→ nối local user/quyền theo thiết kế
→ lưu local Authentication và xử lý kết quả login
```

Các endpoint mặc định thường là `/oauth2/authorization/google` và `/login/oauth2/code/google`. Callback do filter Security xử lý; không nhất thiết có Controller nhận code trong source của bạn. [Spring Core configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html).

App vẫn có Controller/Service/Repository cho nghiệp vụ. Lỗi protocol trong filter đi qua cơ chế failure handling Security/OAuth2, không mặc định được MVC `@RestControllerAdvice` bắt. AppException có thể được dùng trong service nội bộ, nhưng chỗ tích hợp phải chuyển lỗi theo luồng authentication phù hợp.

### 8.4. Vì sao có session khi API tôi muốn stateless?

Browser phải rời app rồi quay lại, nên app cần nối hai thời điểm. Thiết kế Spring thông thường dùng session để giữ authorization request. Session ở đây không mâu thuẫn với việc một phạm vi API khác dùng Bearer stateless.

Đánh STATELESS lên mọi thứ rồi callback mất trạng thái không được chữa bằng cách bỏ kiểm state. Có thể tách browser login và Bearer API theo chain/phạm vi với chính sách rõ. Request tương lai dùng session hay token là quyết định kiến trúc, không phải OIDC bắt mọi API phải dùng cùng một kiểu.

## 9. Map danh tính bên ngoài sang user nội bộ

### 9.1. Một mapping cụ thể

```text
Google identity:
  issuer = provider Google đã được xác minh
  sub    = G100

Local mapping:
  (issuer, G100) → shopcore user 42

Shopcore user 42:
  status = ACTIVE
  roles  = USER
```

Khóa danh tính bên ngoài là **issuer + subject đã xác minh**. Email dùng làm thông tin liên hệ/hiển thị theo policy; không tự xem email là khóa bất biến. Với Google, `sub` được khuyến nghị cho định danh ổn định. [Google ID token claims](https://developers.google.com/identity/openid-connect/openid-connect#an-id-tokens-payload).

### 9.2. Ba kết quả khác nhau khi login

1. **Identity đã có:** tìm được user 42, kiểm trạng thái và nạp quyền local.
2. **Identity mới:** tùy policy, tạo user mới hoặc từ chối đăng ký mới; không có quy tắc bắt buộc phải tự đăng ký.
3. **Identity mới nhưng email trùng một user cũ:** không tự nối chỉ vì email bằng nhau. Cần quy trình linking chứng minh quyền sở hữu tài khoản đích, chẳng hạn user đã đăng nhập local và chủ động liên kết.

`email_verified=true` là claim có ý nghĩa theo provider; nó không tự thay thế chính sách chứng minh quyền liên kết vào một local account đang tồn tại.

Nếu email của G100 đổi, mapping vẫn trỏ user 42. Nếu user 42 bị khóa, Google xác thực G100 thành công cũng không buộc shopcore cho login.

Khi triển khai, unique constraint trên `(issuer, subject)` và transaction giúp tránh callback đồng thời tạo mapping trùng. Đây là áp dụng kiến thức SQL bạn đã học; chỉ `if not exists` ở Java chưa bảo đảm không có race.

### 9.3. Scope khác role local

Scope `email` cho thông tin email không cấp quyền đọc mọi customer của shopcore. Scope Calendar read không cấp Product ADMIN. Những quyền đó nằm ở những tài nguyên/hệ thống khác nhau.

Shopcore phải đưa local user ID/authorities phù hợp vào Authentication thực tế. Chỉ ghi role vào DB mà không nối vào principal của session/token chưa chắc làm rule kiểm quyền thay đổi.

### 9.4. Sau login có cần phát JWT nữa không?

**Không bắt buộc.** Hai thiết kế minh họa:

| Thiết kế | Request tiếp theo mang gì? | Việc app phải xử lý |
|---|---|---|
| Backend session | Cookie session | Lưu/khôi phục authentication, bảo vệ cookie/CSRF và quyền |
| Local Bearer API | Access token được API local chấp nhận | Phát hoặc tích hợp issuer, kiểm token/quyền, giao credential và refresh/logout |

Nếu dùng JWT local, token đó được cấp theo local user/policy sau bước Google đã được xác minh. Không đổi tên Google ID token thành “shopcore access token” rồi xem như xong thiết kế.

Với browser, backend/BFF giữ provider token phía server và frontend dùng session cũng là lựa chọn phù hợp nhiều hệ thống. Không tự bắt frontend cầm mọi token chỉ vì backend dùng OAuth2.

## 10. Refresh, logout và thu hồi quyền thuộc phạm vi nào?

### 10.1. Refresh provider khác refresh của shopcore

Google access token hết hạn → nếu đã được cấp Google refresh token và nó còn hợp lệ, app có thể xin token mới theo chính sách Google.

Local shopcore access token hết hạn → dùng cơ chế local của shopcore/issuer nội bộ. Google refresh token không mặc nhiên đổi ra local access token và ngược lại.

Refresh token không được bảo đảm có trong mọi token response. Với Google, nhu cầu truy cập offline, consent và điều kiện cấp của provider có liên quan; phải đọc policy thực tế. Nó cũng có thể hết hiệu lực hoặc bị thu hồi, nên app cần xử lý yêu cầu user authorize lại. [Google web-server OAuth2, refresh/offline access](https://developers.google.com/identity/protocols/oauth2/web-server).

### 10.2. Bốn hành động thường bị gọi chung là logout

| Hành động | Đối tượng bị thay đổi |
|---|---|
| Kết thúc session shopcore | Phiên local |
| Revoke local refresh token/family | Khả năng refresh local; access token còn theo policy riêng |
| Logout phiên provider | Phiên đăng nhập ở nhà cung cấp, nếu có flow hỗ trợ và được dùng |
| Thu hồi consent/token provider | Quyền app dùng tài nguyên provider theo cơ chế thu hồi |

Logout local không tự logout Google. User bấm Google Login lại và vào nhanh vì phiên Google còn tồn tại là hành vi có thể đúng.

Các cơ chế OIDC logout của provider là tính năng/đặc tả liên quan riêng, phải kiểm hỗ trợ. Không suy ra chỉ vì provider hỗ trợ OIDC login thì mọi kiểu logout liên thông đều tự hoạt động.

## 11. Nhận diện flow khác mà chưa cần đào sâu

Grant/grant type mô tả cơ chế/căn cứ trao đổi để cấp token trong một flow; scope mô tả phạm vi quyền. `grant_type=authorization_code` và scope `email` trả lời hai câu hỏi khác nhau, không phải hai cách viết cùng một thứ.

| Flow | Cần biết đến mức nào? |
|---|---|
| Authorization code + PKCE | Trọng tâm cho luồng user hiện đại trong bài; áp dụng theo loại client/provider |
| Client credentials | Ứng dụng/máy xin quyền với danh tính ứng dụng; không có user vừa login trong flow này |
| Device authorization | Nhận diện cho thiết bị khó nhập liệu; không phải nội dung phải triển khai ở đây |
| Implicit/password grant trong tutorial cũ | Không chọn lại theo quán tính; có rủi ro và bị BCP hiện hành hạn chế/loại bỏ |

Ví dụ job đồng bộ dữ liệu chạy phía server có thể dùng một cơ chế machine identity phù hợp provider; không giả danh đó là user vừa consent. User giao quyền truy cập tài liệu của họ là tình huống khác, cần đúng ngữ cảnh và scope.

Không dùng password grant để yêu cầu user đưa password Google cho shopcore. Với triển khai mới, dựa trên hướng dẫn bảo mật hiện hành và loại client cụ thể. [OAuth Security BCP](https://www.rfc-editor.org/rfc/rfc9700.html).

## 12. Bảng nối hiện tượng với chỗ cần hiểu

| Hiện tượng | Đọc theo ý nghĩa |
|---|---|
| Redirect URI mismatch | Callback không khớp registration/provider, có thể liên quan URL public/proxy |
| Callback mất authorization request/state sai | Không nối được phản hồi với lần bắt đầu; kiểm nơi lưu trạng thái/cookie/chain |
| Đổi code thất bại | Kiểm code đã dùng/hết hạn, client credential, redirect, PKCE và lỗi provider |
| Decode ID token được nhưng login bị từ chối | Decode chưa chứng minh issuer/audience/chữ ký/thời gian/nonce hợp lệ |
| Login Google xong API local vẫn 401 | Chưa có credential mà API local chấp nhận, hoặc giao credential/chain sai |
| Login xong vẫn không có ADMIN | Danh tính provider không tự cấp local role; kiểm mapping/policy |
| Logout rồi Google Login không hỏi password | Provider session có thể vẫn còn, khác session local |
| Token còn hạn nhưng Google API từ chối | Có thể sai API, thiếu scope, bị thu hồi hoặc điều kiện khác; đọc phản hồi cụ thể |

Không đoán nguyên nhân chỉ từ một status code. Trước hết xác định lỗi ở redirect, token exchange, OIDC validation, local mapping hay request nghiệp vụ tiếp theo.

## 13. Giữ lại những gì cho Backend → AI Engineering?

Ví dụ một trợ lý AI có ba bước:

1. **User login bằng Google:** OIDC giúp biết danh tính bên provider; backend map local user/tenant.
2. **User cho phép đọc Calendar:** OAuth2 cấp quyền Google API theo consent/scope cần thiết.
3. **User hỏi trợ lý:** backend kiểm phiên/token local, quyền dữ liệu, quota và chính sách sử dụng trước khi gọi tool/model.

Ba bước không cấp quyền thay nhau. Prompt “hãy đọc lịch của Bình” không cho phép dùng credential của Bình; đăng nhập Google không tự cho truy cập kho tài liệu mọi tenant. Đây là cách áp dụng khái niệm trong bài, không phải một quyền mới của OAuth2/OIDC dành riêng cho AI.

### Bảng tra nhanh sau khi đọc

| Nếu đang phân vân | Nhớ ý này |
|---|---|
| OAuth2 hay OIDC? | Quyền API và danh tính đăng nhập là hai mục tiêu liên quan nhưng khác nhau |
| Client là ai? | Xem bên nào thực hiện protocol; không tự đồng nhất với frontend |
| Code để làm gì? | Đổi token, không gọi API nghiệp vụ |
| ID token để làm gì? | OIDC client kiểm kết quả danh tính |
| Access token để làm gì? | Gọi đúng API/phạm vi mà token được cấp |
| JWT có phải OAuth2? | JWT là định dạng; OAuth2 là giao thức/khung cấp quyền |
| Tại sao cần local user? | Để ứng dụng giữ trạng thái, role, tenant và dữ liệu của mình |
| Tại sao vẫn cần Security Core? | Để thực thi authentication/authorization với request thật |

Bạn không cần học lại phần JWT đã nắm. Chỉ cần dùng nền đó để hiểu **token nào dành cho bên nào và được tin trong ngữ cảnh nào**.

## Tài liệu và video nên xem

Các nguồn được đối chiếu ngày 2026-11-23; nguồn Spring online có thể khác major project. Bài không yêu cầu nâng version hay sửa POM.

| Nhu cầu | Nguồn nên mở |
|---|---|
| Xem Google flow cụ thể | [Google OpenID Connect](https://developers.google.com/identity/openid-connect/openid-connect) |
| Xem Spring khớp với code từng dùng | [OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html), [Core](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html) |
| Tra hợp đồng danh tính | [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html) |
| Tra discovery/keys | [OIDC Discovery](https://openid.net/specs/openid-connect-discovery-1_0.html) |
| Tra bảo mật flow hiện đại | [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html), [OWASP OAuth2](https://cheatsheetseries.owasp.org/cheatsheets/OAuth2_Cheat_Sheet.html) |
| Tra cách gọi Google API/refresh | [Google OAuth2 web-server applications](https://developers.google.com/identity/protocols/oauth2/web-server) |

Video có thể tìm theo thứ tự: `OAuth2 vs OpenID Connect explained` → `Authorization Code Flow PKCE explained` → `Spring Security OIDC Google login flow`. Đây là cụm tìm kiếm, không phải các video đã được xem/kiểm chứng. Khi xem, đối chiếu loại token và vai trò của từng bên thay vì chỉ chép cấu hình.

[Về mục lục M3-4](README.md). File này là điểm đọc tổng hợp theo yêu cầu mới nhất; tài liệu/đề cũ chỉ để tra cứu, không có bài tập mới hoặc thay đổi điểm/trạng thái học.
