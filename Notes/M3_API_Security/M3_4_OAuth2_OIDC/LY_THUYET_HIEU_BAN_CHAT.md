# M3-4 · OAuth2 / OIDC — hiểu đăng nhập Google và quyền nội bộ

**Điểm đọc hiện hành:** nếu bạn đã quen Security/JWT và muốn đọc một bài duy nhất, dùng [bài tổng hợp OAuth2/OIDC](README_OAUTH2_OIDC_TONG_HOP.md). File này là lựa chọn chia nhỏ thành 3 lesson, không cần đọc cả hai bản.

> Bản lý thuyết ngày 2026-11-23, chia 3 lesson, không có bài tập hay đề thi. Đọc sau [JWT](../M3_3_JWT/LY_THUYET_HIEU_BAN_CHAT.md). Chỉ mô tả kiến trúc, không khẳng định shopcore đã tích hợp Google.

Câu xuyên suốt: **Google giúp xác nhận danh tính; shopcore vẫn quyết định tài khoản nội bộ và quyền của người đó.** Bạn không cần tự xây Authorization Server hay học thuộc mọi tham số giao thức.

## Lesson 1 · OAuth2, OIDC, JWT và bốn vai trò

### 1.1. Ba từ này không thay thế nhau

| Khái niệm | Trả lời câu hỏi | Ví dụ |
|---|---|---|
| OAuth2 | Ứng dụng được cấp quyền truy cập tài nguyên thế nào? | Cho một app đọc Google Calendar trong phạm vi đã đồng ý |
| OIDC | Ứng dụng xác minh danh tính người đăng nhập qua provider thế nào? | Google xác nhận người đang đăng nhập là chủ thể X |
| JWT | Một tập claims được biểu diễn theo định dạng nào? | ID token dạng JWT được ký |

OAuth2 là khung ủy quyền. OIDC thêm lớp danh tính lên OAuth2, có quy tắc về ID token để client xác minh người đăng nhập. JWT là định dạng và có thể xuất hiện trong nhiều thiết kế khác nhau. **Có JWT không có nghĩa đã triển khai OAuth2; có OAuth2 access token không có nghĩa đã có đầy đủ bằng chứng OIDC login.** [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html).

Ví dụ Google Login sử dụng OIDC để shopcore nhận danh tính đã xác minh. Nếu app còn xin quyền đọc Calendar, đó là nhu cầu truy cập Google API riêng. Đăng nhập không tự cho đọc toàn bộ dữ liệu Google.

### 1.2. Ai đang đóng vai nào?

Giả sử shopcore là backend web thực hiện đăng nhập qua Google:

| Vai trò OAuth2 | Thành phần trong ví dụ | Ý nghĩa |
|---|---|---|
| Resource owner | Người dùng | Người có quyền cấp truy cập tài nguyên tương ứng |
| Client | Backend shopcore | Ứng dụng xin quyền/đăng nhập qua provider |
| Authorization server | Google | Nhận luồng authorization, cấp token |
| Resource server | Google API | Nhận access token để phục vụ dữ liệu được cấp quyền |

Trong OIDC, Google còn là OpenID Provider; shopcore là relying party nhận và xác minh thông tin danh tính. Browser chủ yếu chuyển hướng và mang user qua các màn hình, không mặc định là OAuth client trong kiến trúc backend này. [Các vai trò OAuth2](https://www.rfc-editor.org/rfc/rfc6749.html#section-1.1).

Cũng backend shopcore đó, khi bảo vệ API nội bộ bằng access token của mình, có thể đóng vai resource server trong **một quan hệ khác**. Vai trò nói về quan hệ giao tiếp đang xét, không phải nhãn duy nhất gắn vĩnh viễn lên một server.

### 1.3. Vì sao không lấy mật khẩu Google đưa cho shopcore?

Người dùng đăng nhập trên miền của Google. Shopcore nhận kết quả giao thức đã được xác minh, không cần giữ password Google. Nhờ đó app không phải thu thập mật khẩu provider; người dùng có thể quản lý quyền đã cấp ở provider.

Client ID nhận diện ứng dụng, không phải mật khẩu của user. Client secret là credential của backend confidential client, phải giữ phía server. Không nhúng secret đó vào JavaScript frontend, repo hoặc app mobile rồi nghĩ vẫn bí mật.

Public client như SPA/mobile không giữ được secret theo cách backend có thể giữ; thiết kế phải phù hợp loại client. Không sao chép nguyên setup backend vào frontend. [OAuth Security BCP](https://www.rfc-editor.org/rfc/rfc9700.html).

### 1.4. Bốn thứ rất dễ nhầm

| Thứ nhận được | Dùng để làm gì | Không được suy ra |
|---|---|---|
| Authorization code | Đổi ở token endpoint trong luồng tương ứng | Không phải access token gọi API |
| ID token | Bằng chứng danh tính gửi cho OIDC client | Không phải token gọi mọi API |
| Google access token | Gọi Google API theo scope/audience tương ứng | Không tự cấp ADMIN của shopcore |
| Local session hoặc local access token | Duy trì đăng nhập/quyền của shopcore theo thiết kế | Không mặc nhiên có quyền Google API |

ID token được phát hành cho client cụ thể; cần kiểm audience tương ứng. API không được nhận một token bất kỳ rồi chỉ vì chữ ký Google đúng mà xem đó là quyền vào shopcore.

### Tài liệu / video cho Lesson 1

- [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html): đọc phần giới thiệu và ID token.
- [OAuth2 roles](https://www.rfc-editor.org/rfc/rfc6749.html#section-1.1): đối chiếu bảng vai trò.
- Video tìm `OAuth2 OpenID Connect JWT difference authorization code explained`.

## Lesson 2 · Theo một lần bấm “Đăng nhập Google”

### 2.1. Chọn kiến trúc cụ thể để không phải đoán

Bài dùng **backend servlet Spring là confidential client**, Google là provider. Browser điều hướng tới backend để bắt đầu login. Đây không phải ví dụ SPA tự giữ token provider và cũng không phải một hệ thống đã được dựng sẵn trong repo.

```mermaid
sequenceDiagram
    participant U as Browser
    participant S as Backend shopcore
    participant G as Google
    U->>S: Bắt đầu đăng nhập
    S-->>U: Redirect tới authorization endpoint
    U->>G: Đăng nhập và đồng ý nếu cần
    G-->>U: Redirect về callback với code và state
    U->>S: Gọi callback
    S->>G: Đổi code ở token endpoint
    G-->>S: Token response
    S->>S: Xác minh OIDC và map local user
    S-->>U: Hoàn tất đăng nhập theo thiết kế local
```

Không cần thuộc sơ đồ. Hiểu hai đường khác nhau: **browser đi qua redirect; backend trao đổi code trực tiếp với provider**.

### 2.2. Diễn giải từng bước

1. **Bắt đầu:** với cấu hình Spring OAuth2 Login thông thường, browser vào `/oauth2/authorization/google`. Framework tạo authorization request và lưu thông tin ràng buộc với lần bắt đầu đó.
2. **Đi tới Google:** request có client ID, redirect URI, scope và các tham số bảo vệ thích hợp. `openid` yêu cầu OIDC; `profile/email` xin thông tin hồ sơ tương ứng, không phải quyền ADMIN.
3. **Google xác thực người dùng:** nếu đã có phiên Google, có thể không cần nhập lại password; màn hình consent có xuất hiện hay không tùy quyền/phiên/chính sách provider.
4. **Callback:** browser được đưa về redirect URI đã đăng ký, thường `/login/oauth2/code/google`. Backend đối chiếu state với luồng đã bắt đầu. Callback không phải JSON email tùy ý từ frontend.
5. **Đổi code:** backend gửi code tới token endpoint, kèm các thông tin xác thực/ràng buộc cần thiết của loại client và flow. Code có hạn ngắn và dùng một lần; không đưa nó vào Bearer header để gọi Product API.
6. **Xác minh:** thư viện OIDC kiểm token theo provider/registration: khóa tin cậy, issuer, audience, thời gian và nonce khi có sử dụng. Parse được payload chưa đủ.
7. **Map nội bộ:** shopcore tìm hoặc tạo liên kết với local user, kiểm trạng thái và lấy quyền local.
8. **Kết thúc:** lưu local authentication theo thiết kế session hoặc cấp credential local theo kiến trúc đã chọn. Google không tự cấu hình nốt mọi API của shopcore.

Spring OAuth2 Login triển khai authorization code flow; callback mặc định do Security xử lý, không bắt bạn tự viết Controller nhận code rồi tự kiểm token bằng tay. [Spring OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html), [Core configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html).

### 2.3. State, nonce, PKCE khác nhau thế nào?

| Cơ chế | Gắn hai thứ nào với nhau? | Ý nghĩa cần giữ |
|---|---|---|
| State | Authorization response với request đã bắt đầu | Giúp tránh nhận nhầm/giả mạo phản hồi login |
| Nonce | ID token với yêu cầu OIDC tương ứng | Giúp phát hiện replay/nhầm ngữ cảnh khi được dùng và kiểm đúng |
| PKCE | Authorization code với bên giữ code verifier | Code bị lấy riêng chưa đủ để đổi token |

PKCE dùng verifier bí mật cho lần đăng nhập, gửi challenge ở bước authorization và verifier ở bước đổi code. Nó khác client secret: verifier thuộc lần trao đổi, secret nhận diện confidential client. [RFC 7636](https://www.rfc-editor.org/rfc/rfc7636.html).

Đừng xem ba cơ chế là từ đồng nghĩa hoặc tự tắt kiểm state để callback “chạy được”. Mức yêu cầu còn tùy flow và client; bảo mật hiện hành yêu cầu PKCE cho public clients và khuyến nghị cho confidential clients. Không khẳng định mọi bản Spring tự bật PKCE cho mọi confidential client: phải xem cấu hình/phiên bản và request thực tế khi triển khai. [OAuth Security BCP](https://www.rfc-editor.org/rfc/rfc9700.html#section-2.1.1).

### 2.4. Config đang nối những thứ gì?

Không cần thuộc YAML; cần nhận diện ý nghĩa:

| Cấu hình | Tác dụng |
|---|---|
| Client ID | Provider biết ứng dụng nào đang xin login/quyền |
| Client secret | Backend chứng minh danh tính client theo phương thức phù hợp |
| Provider/issuer | Xác định bên tin cậy và metadata/endpoints/keys |
| Redirect URI | Địa chỉ nhận callback được provider chấp nhận |
| Scopes | Phạm vi xin, với `openid` cho OIDC |

Redirect URI phải khớp registration theo quy tắc provider; không cho tham số tùy ý chuyển credential sang một domain không tin cậy. Với reverse proxy, URL công khai và cấu hình forwarding đáng tin cần nhất quán. [Google OIDC setup](https://developers.google.com/identity/openid-connect/openid-connect).

Backend thường cần lưu trạng thái handshake qua redirect; cấu hình session mặc định thường phục vụ việc đó. Đánh `STATELESS` lên toàn bộ browser login rồi mất authorization request là lỗi kiến trúc/cấu hình cần sửa, không phải lý do bỏ state. Có thể tách browser login và Bearer API thành phạm vi/chain có policy riêng.

### 2.5. Lỗi xuất hiện ở đoạn nào?

| Hiện tượng | Nhóm nguyên nhân cần hiểu |
|---|---|
| Redirect URI mismatch | Registration không khớp callback thực tế |
| Callback thiếu/sai state hoặc mất authorization request | Không ràng buộc được callback với lần bắt đầu |
| Token exchange thất bại | Code/credential/client/redirect hoặc điều kiện trao đổi không hợp lệ |
| ID token không hợp lệ | Không đủ điều kiện để tin danh tính |
| Google hợp lệ nhưng local user bị khóa | Policy nội bộ từ chối local login |

Các lỗi authentication trong luồng filter thường đi vào handler OAuth2/Security, không mặc định là AppException được ControllerAdvice bắt. Một lỗi startup thiếu config lại là nhóm khác: chưa có request HTTP nào để xử lý.

### Tài liệu / video cho Lesson 2

- [Spring OAuth2 Login Core](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html): callback và registration.
- [Google OIDC](https://developers.google.com/identity/openid-connect/openid-connect): luồng cụ thể của provider.
- [PKCE](https://www.rfc-editor.org/rfc/rfc7636.html): chỉ cần hiểu challenge/verifier.
- Video tìm `Spring OAuth2 Login authorization code state nonce PKCE flow`.

## Lesson 3 · Từ danh tính Google đến tài khoản và quyền shopcore

### 3.1. Email không phải khóa liên kết duy nhất đáng tin

Danh tính bên ngoài nên được nhận diện bằng cặp **issuer + subject (`sub`) đã được xác minh**. Email có thể thay đổi; cùng email không tự chứng minh một identity mới được quyền chiếm local account đang có. Google khuyến nghị dùng `sub` làm định danh ổn định. [Google: ID token claims](https://developers.google.com/identity/openid-connect/openid-connect#an-id-tokens-payload).

Một mô hình minh họa:

```text
users: id, display_name, status, local_roles
external_identities: issuer, subject, user_id
UNIQUE(issuer, subject)
```

Email có thể lưu làm thông tin liên hệ/snapshot, nhưng không thay khóa identity. Đây là mô hình giải thích, không phải yêu cầu bạn code schema ngay.

### 3.2. Luồng mapping chạy ra sao?

```text
Danh tính OIDC đã xác minh
→ tìm external identity theo issuer/sub
→ đã có: lấy local user tương ứng
→ chưa có: áp chính sách đăng ký hoặc liên kết tài khoản
→ kiểm local user có được đăng nhập không
→ nạp local roles/local user ID
→ hoàn tất Authentication của shopcore
```

Ví dụ lần đầu Google subject G100 được gắn local user 42. Lần sau email hiển thị đổi nhưng issuer/G100 không đổi thì vẫn tìm user 42. Không tạo user mới chỉ vì email đổi.

Một trường hợp khác: identity Google mới có email giống user 42 nhưng chưa có mapping. Không tự link chỉ vì trùng email, kể cả có claim email_verified mà chưa có chính sách bảo đảm ownership. Có thể yêu cầu người dùng đăng nhập local rồi chủ động liên kết, kèm xác thực lại nếu cần. User đích phải lấy từ trạng thái server đáng tin, không từ `linkToUserId` tùy ý trên request.

Nếu hai callback cùng tạo identity, DB unique constraint và transaction bảo vệ tính nhất quán. Đây là liên hệ với SQL/transaction, không có nghĩa chỉ cần `if not exists` ở Java là đủ.

### 3.3. Google login đúng nhưng vẫn không được vào app?

Được. Google trả lời danh tính của người dùng bên Google. Shopcore có thể đã khóa local user, chưa cho đăng ký mới hoặc yêu cầu chấp nhận điều kiện riêng. ADMIN phải do policy local cấp, không suy từ email, tên hiển thị hay một chuỗi do client gửi.

Quyền phải nằm trong Authentication thực tế mà các request dùng. Chỉ cập nhật role trong DB nhưng principal của session vẫn dùng authorities cũ thì không tự đổi kết quả kiểm quyền. Khi tích hợp Spring, mapping user/authorities phải nối vào luồng login, không chỉ là thao tác ghi DB sau cùng.

### 3.4. Login xong dùng session hay JWT?

**Thiết kế A — browser session:** backend hoàn tất local login, browser có cookie session, request sau được khôi phục Authentication từ session. Giữ bảo vệ CSRF và cấu hình cookie thích hợp. Không cần bắt buộc sinh JWT chỉ vì login bằng Google.

**Thiết kế B — Bearer API local:** sau khi xác minh provider và map local user, hệ thống cấp token của shopcore theo policy; API nhận và kiểm token local đó. Cần thiết kế cách giao credential cho client, refresh và logout. Không redirect access/refresh token trong query string vì URL có thể lọt vào lịch sử/log và các kênh khác.

Đó là hai lựa chọn kiến trúc, không phải hai bước bắt buộc nối tiếp. Google ID token không tự trở thành local access token. Đăng nhập thành công ở callback cũng chưa chứng minh client đã có cách gọi API stateless đúng.

### 3.5. Logout khỏi đâu?

| Hành động | Điều thực sự thay đổi |
|---|---|
| Logout session shopcore | Phiên local bị kết thúc theo cấu hình |
| Revoke local refresh token | Không đổi tiếp được bằng refresh credential đó; access JWT còn theo policy riêng |
| Logout Google | Phiên provider, cơ chế/phạm vi riêng |
| Thu hồi quyền đã cấp cho app ở Google | Quyền/token provider bị ảnh hưởng theo cơ chế provider |

Local logout không tự xóa phiên Google trên browser. Lần login sau có thể diễn ra nhanh vì Google vẫn nhận ra user. Không có lỗi logic nếu hai phạm vi logout khác nhau.

### 3.6. Liên hệ với AI Engineering và phần có thể để sau

Một ứng dụng AI có thể dùng Google/enterprise provider để login rồi map sang user/tenant nội bộ. Backend vẫn kiểm người đó được đọc kho tài liệu nào, gọi model nào và tiêu ngân sách nào. Danh tính từ provider là đầu vào tin cậy sau xác minh; quyền tài nguyên vẫn là trách nhiệm ứng dụng.

Client credentials là flow khác dành cho ứng dụng/máy, không đại diện cho một user vừa login Google. Chỉ cần nhận diện khác biệt này; chưa cần dựng hệ thống cấp quyền service-to-service hay self-host provider trong module này.

Bạn có thể để sau: mọi grant type cũ, tự xây Authorization Server, thuật toán mật mã chi tiết và account linking phức tạp nhiều provider. Cần giữ ngay: vai trò, code flow, loại token, issuer/audience, redirect/secret, liên kết identity và quyền local.

### Tài liệu / video cho Lesson 3

- [Google OIDC claims](https://developers.google.com/identity/openid-connect/openid-connect#an-id-tokens-payload): subject và thông tin danh tính.
- [Spring OAuth2 Login Advanced](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/advanced.html): user service, authorities mapping và handlers khi cần xem code thực tế.
- Video tìm `OIDC local user mapping issuer subject account linking Spring`.

## Ghép ba module vào một bức tranh

```text
Security Core: khung xử lý danh tính và quyền quanh request
JWT: một dạng credential/claims được ký để bên nhận kiểm
OAuth2/OIDC: cách phối hợp với provider để cấp quyền/xác minh danh tính
Service: vẫn thực thi nghiệp vụ và quyền trên tài nguyên cụ thể
```

Chỉ đọc lý thuyết ở giai đoạn này là phạm vi bạn đã chọn. Tài liệu không tự đổi trạng thái hoàn thành, không ghi nhận đã chạy Google Login hay dự án auth end-to-end.
