# M3-5 · Lesson 02 — API bên ngoài chậm/hỏng: chờ bao lâu, thử lại khi nào, trả lỗi ra sao?

> Viết lại ngày 28/11/2026 theo cách học **tư duy rộng, hiểu bản chất, không cần sâu operator/framework**. Đọc khoảng 60–90 phút, có thể chia hai lượt. Bài trước: [Lesson 01](LESSON_01_WEBCLIENT_EXTERNAL_API_FLOW.md).
>
> Mục tiêu: nhìn một lần gọi API thất bại và giải thích được nên chờ, thử lại hay dừng; giữ đúng dữ liệu và hợp đồng trả frontend. Tài liệu này chưa thay code/POM hay xác nhận đã chạy tích hợp trong shopcore.

## 1. Ba câu hỏi của bài

Lesson 1 đã có luồng:

```text
Frontend → Controller → Service → CarrierClient → hãng vận chuyển
Frontend ← response local ← kết quả đã kiểm/mapping ← hãng
```

Khi hãng trả dữ liệu hợp lệ, luồng khá dễ hiểu. Nhưng nếu hãng chậm hoặc lỗi:

1. Backend chờ đến khi nào?
2. Gửi lại request có ích và an toàn không?
3. Cuối cùng frontend nhận kết quả hoặc lỗi gì?

**Phải hiểu:** timeout không chứng minh remote chưa làm gì; retry là một request thật nữa; lỗi provider khác lỗi người dùng; không bịa dữ liệu thành công.

**Chỉ tra cứu khi code:** tên exception, operator Reactor, transport/scheduler, cấu hình timeout cụ thể và công thức jitter. Đề mới không yêu cầu thuộc các chi tiết này.

## 2. Bối cảnh xuyên bài — báo giá vận chuyển

Frontend hỏi `GET /api/shipping/quote?postalCode=700000&weightGrams=500`. Giả sử input hợp lệ và quyền đã được kiểm. Backend dùng API key riêng để hỏi hãng.

Hợp đồng **giả định của bài**, không phải quy tắc cho mọi provider:

| Hãng trả | Ý nghĩa theo hợp đồng |
|---|---|
| 200 + amount không âm, currency VND | Báo giá hợp lệ |
| 404 | Khu vực không được hỗ trợ |
| 401 | API key backend không hợp lệ |
| 429 | Backend đang vượt giới hạn gọi hãng |
| 502/503/504 | Nhóm lỗi tạm policy bài cho phép thử lại |
| Body rỗng/sai cấu trúc, amount âm | Không có báo giá hợp lệ để dùng |

GET báo giá ở đây **chỉ đọc, không tạo đơn/thu tiền**. Đặc điểm đó là cơ sở chọn retry. API thật phải kiểm hợp đồng, không chỉ nhìn tên method rồi đoán mọi side effect.

## 3. Timeout — giới hạn việc mình chờ

### 3.1. Vì sao không chờ mãi?

Hãng bị treo; một người chờ, rồi nhiều người cùng chờ. User không có kết quả, request giữ tài nguyên chờ và khả năng phục vụ các yêu cầu khác có thể bị ảnh hưởng.

Timeout đặt giới hạn: **quá khoảng chờ cho phép, phía mình dừng chờ và xử lý lỗi**. Trong MVC đồng bộ, dùng WebClient không tự làm việc chờ biến mất: nếu block thì thread gọi vẫn chờ. [Spring synchronous use](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-synchronous.html).

### 3.2. Một lần thử khác với toàn công việc

Policy minh họa xuyên bài:

```text
Mỗi lần gọi tối đa:        800 ms
Số lần thử lại tối đa:     1 lần
Nghỉ trước lần thử lại:   100 ms
Tổng operation client:  1800 ms
```

“Thử lại 1 lần” = **tối đa 2 lần gọi**, gồm lần đầu. Không phải lần đầu cộng thêm hai lần nữa.

- Giới hạn mỗi lần gọi tránh một attempt chờ quá lâu.
- Giới hạn tổng bao cả các lần gọi và khoảng nghỉ, tránh tổng thời gian phình ra.
- Nếu hết budget tổng trước, phải dừng, không cố làm đủ số lượt retry.

Hai lần chờ tối đa và một khoảng nghỉ có thời gian danh nghĩa `800 + 100 + 800 = 1700 ms`. Vẫn cần giới hạn tổng làm chốt. Scheduling/overhead có ảnh hưởng; đây không phải bảo đảm đồng hồ hard realtime hoặc con số phù hợp mọi API.

Giới hạn operation client không tự bao cả validation/DB/serialization trước và sau call trong request frontend. Khi code phải phân bổ ngân sách theo feature.

### 3.3. Connect timeout chỉ để nhận diện

Connect timeout giới hạn giai đoạn thiết lập kết nối. Kết nối xong nhưng không có body thì chỉ connect timeout chưa đủ. Không cần thuộc mọi loại timeout; nhớ rằng **phải giới hạn cả việc chờ kết quả**, không chỉ lúc kết nối.

### 3.4. Timeout không điều khiển toàn bộ bên kia

Ngừng chờ không chứng minh provider chưa nhận, chưa xử lý hoặc đã dừng tác vụ. Với thu tiền/tạo đơn/gửi email, tác dụng có thể đã xảy ra dù response không về.

## 4. Retry — thêm một request, không sửa mọi lỗi

### 4.1. Khi nào có ích?

Hãng quá tải trong chốc lát rồi hoạt động lại. Một lần thử có giới hạn có thể lấy được quote mà không bắt user tự bấm lại.

Nhưng key sai thì gửi lại cùng key thường vẫn sai. JSON vi phạm contract thì gọi liên tục không tự sửa ý nghĩa dữ liệu. Retry còn tăng tải, thời gian và có thể tốn quota/tiền.

### 4.2. Chọn lỗi được retry theo policy

| Tình huống | Bài này xử lý thế nào? | Lý do |
|---|---|---|
| GET quote gặp 502/503/504 | Retry tối đa 1 lần nếu còn budget | Có thể tạm thời; thao tác chỉ đọc theo contract |
| Một attempt GET hết giờ, tổng budget còn | Retry tối đa 1 lần | Có thể lấy lại kết quả, không tạo payment/order |
| 404 unsupported | Không retry | Kết quả business theo contract |
| 401 key sai | Không retry | Cần kiểm credential/config |
| 429 quota | Không retry ngay | Dồn thêm request thường không giúp |
| Body rỗng/sai/âm | Không tự retry | Chưa có cơ sở coi là lỗi tạm phù hợp retry |
| Network error chưa phân loại | Không tự retry trong ví dụ bảo thủ | Chưa xác định nguyên nhân/độ an toàn; policy thật có thể phân loại thêm |

Không suy ra mọi 5xx luôn được retry hay mọi network error đều bị cấm. Phải xét tác vụ, loại lỗi, số lần và thời gian. HTTP phân biệt tính idempotent; thao tác có thể tạo tác dụng trùng cần cơ sở an toàn trước khi tự retry. [HTTP semantics](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2).

### 4.3. Backoff và jitter

**Backoff**: nghỉ một khoảng trước khi gọi lại thay vì dồn request lúc hãng đang lỗi. **Jitter**: làm thời điểm thử lại lệch nhau một chút, tránh nhiều client đồng loạt gọi lại cùng lúc.

Ví dụ ở bài dùng nghỉ 100 ms cố định để dễ trace; không kiểm công thức jitter. Reactor có cấu hình backoff, filter và giới hạn retry, cần đọc đúng khi code. [RetryBackoffSpec](https://projectreactor.io/docs/core/release/api/reactor/util/retry/RetryBackoffSpec.html).

### 4.4. 429 và Retry-After

429 biểu thị giới hạn số request; response **có thể** có Retry-After gợi ý khi thử lại, không phải lúc nào cũng có. [RFC 6585](https://www.rfc-editor.org/rfc/rfc6585.html#section-4).

Nếu hãng yêu cầu chờ 30 giây mà operation chỉ có 1,8 giây, không giữ request này chờ 30 giây rồi nói vẫn tuân budget. Cần dừng/phản hồi phù hợp, hoặc chọn thiết kế khác nếu business cần. Bài không bắt dựng queue để giải quyết ví dụ.

## 5. Theo một lần retry để thấy thứ tự

```mermaid
sequenceDiagram
    participant F as Frontend
    participant S as Shopcore
    participant P as Carrier
    F->>S: Xin báo giá
    S->>P: Lần gọi 1
    P-->>S: 503 sau 300 ms
    Note over S: Còn lượt và budget, nghỉ 100 ms
    S->>P: Lần gọi 2
    P-->>S: 200 và quote hợp lệ sau 400 ms
    S-->>F: 200 và quote của shopcore
```

1. Frontend chỉ gửi **một** request tới shopcore.
2. Call hãng đầu gặp lỗi tạm; backend chưa trả lỗi cuối vì policy còn cho retry.
3. Nghỉ rồi gọi lần 2, vẫn phải nằm trong budget.
4. Quote lần 2 hợp lệ thì kiểm/mapping rồi mới success.
5. Thời gian minh họa là `300 + 100 + 400 = 800 ms`, chưa tính overhead khác.

Nếu lần 2 cũng 503 thì dừng, không có lần 3. Nếu budget tổng hết trước thì dừng vì timeout, không khởi động lại cả operation vô hạn.

Một request frontend không đồng nghĩa chỉ một request hãng. Nếu nhiều tầng cùng retry, số call có thể nhân lên; phải biết tầng nào sở hữu policy. Không cần học gateway cụ thể để hiểu rủi ro này.

## 6. Error mapping — dịch lỗi về hợp đồng shopcore

### 6.1. Hai HTTP boundary không có cùng ý nghĩa

Provider 401 ở bài là **key backend sai**, không phải token frontend sai. Bắt user login lại không sửa được key đó.

Provider 404 là **khu vực không hỗ trợ**, không đồng nghĩa Product local bị mất. Phải hiểu contract hãng trước khi quyết định local response.

WebClient `retrieve()` có cách xử lý lỗi HTTP mặc định và cho tùy biến; nó không tự biết business của shopcore. [Spring retrieve/onStatus](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-retrieve.html).

### 6.2. Bảng policy local để tra, không học vẹt mã

| Kết quả cuối của client | HTTP local minh họa | Code lỗi an toàn |
|---|---|---|
| Khu vực unsupported | 422 | SHIPPING_UNSUPPORTED |
| Key backend sai | 502 | SHIPPING_PROVIDER_ERROR |
| Lỗi tạm tiếp diễn sau khi hết retry | 502 | SHIPPING_PROVIDER_ERROR |
| Response không hợp lệ/network error chưa khôi phục | 502 | SHIPPING_PROVIDER_ERROR |
| Quota hãng đang chặn | 503 | SHIPPING_TEMPORARILY_UNAVAILABLE |
| Hết giới hạn chờ/budget | 504 | SHIPPING_PROVIDER_TIMEOUT |

Đây là **quyết định ví dụ**, không phải mọi app buộc map y hệt. Đề được tra bảng; chấm ý nghĩa/phân loại, không bắt thuộc số. User vượt rate limit của shopcore là tình huống khác; local 429 có thể phù hợp. Không tự đổ quota tài khoản backend ở provider cho user.

Error body rút gọn:

```json
{"code":"SHIPPING_PROVIDER_TIMEOUT","message":"Chưa lấy được báo giá đúng thời hạn"}
```

Nếu app đang dùng ProblemDetail hoặc wrapper, giữ contract đó và bổ sung code theo thiết kế, không bắt đổi sang JSON này. Không trả raw provider body, secret, stack trace hoặc URL chứa credential ra frontend.

### 6.3. Ai chịu trách nhiệm?

```text
CarrierClient/adapter: gọi hãng, kiểm response, phân loại lỗi tích hợp
→ Service: xử lý ý nghĩa business, ví dụ unsupported
→ ControllerAdvice/handler MVC: dựng status và body local an toàn
→ Frontend: nhận kết quả theo contract shopcore
```

Client hiểu hãng; Service hiểu business local; handler hiểu cách biểu diễn HTTP local. Có thể đặt một số mapping khác nhau theo kiến trúc, nhưng không forward raw error máy móc.

AppException/ErrorCode phù hợp lỗi business theo style bạn quen. Lỗi kỹ thuật có thể dùng exception riêng rồi handler trả code/message; không cần nhét mọi network error vào enum business. Exception từ call client trong MVC có thể được Advice xử lý; lỗi Security trước Controller vẫn có handler Security riêng.

## 7. Đọc thuật toán thay cho chuỗi operator

Đây là **mã giả để hiểu luồng**, không phải Java hoàn chỉnh để paste chạy:

```text
bắt đầu ngân sách tổng
lặp tối đa 2 lần gọi:
    nếu budget tổng đã hết: báo timeout
    gọi GET trong giới hạn attempt và budget còn lại
    nếu quote đạt contract: mapping rồi trả kết quả
    phân loại lỗi
    nếu không được retry, hết lượt hoặc hết thời gian:
        dừng và đưa lỗi đúng loại ra ngoài
    nghỉ theo policy trong budget còn lại
    thử lại
handler trả status/body local an toàn từ lỗi cuối
```

Khi code, phải thực sự đặt giới hạn ở vị trí phù hợp và kiểm hành vi client/transport. Tên một operator không tự chứng minh policy đúng. Code Reactor trước đây giữ tại [bản lưu](LESSON_02_TIMEOUT_RETRY_ERROR_MAPPING__TRUOC_2026_11_28.md), chỉ tra lúc triển khai, không là yêu cầu thuộc lòng của đề mới.

## 8. Fallback — phương án thay thế có được business chấp nhận không?

Hãng không có kết quả, backend trả `fee=0` để “frontend đừng thấy lỗi”: đó là success giả vì 0 nghĩa là miễn phí trong contract hiện tại.

Nếu dùng quote cũ, phải có policy: quote của trường hợp nào, còn đủ mới không, có được phép dùng không, response có nói rõ cache/stale/thời điểm không? Contract hiện tại không có thì không tự thêm fallback.

Fallback không bắt buộc. Nhiều feature nên báo tạm chưa có quote thay vì trả dữ liệu khiến quyết định sai. Không cần dựng cache/circuit breaker trong lesson này.

## 9. Payment cũng timeout nhưng không retry cùng cách

Provider đã thu tiền, response mất, backend timeout. Không thể kết luận chưa thu chỉ từ timeout.

- Giữ mã tác vụ/giao dịch để tra cứu/đối soát.
- Nếu provider có chống trùng/idempotency, tuân **hợp đồng thật**, dùng lại key cho cùng ý định/payload theo điều kiện hỗ trợ.
- Key mới có thể được xem là giao dịch mới. Tự thêm header không làm provider tự hỗ trợ chống trùng.
- Rollback DB local không tự rollback payment. Chưa rõ kết quả thì không tạo lần thu mới mù quáng.

Chưa cần dựng Saga hay transaction phân tán. Chỉ cần phân biệt call đọc với tác vụ có side effect cần bảo vệ. Không mặc định GET là miễn quota hoặc POST không bao giờ có contract retry an toàn.

## 10. Biết cần kiểm gì, không cần thuộc code testing

| Tình huống giả lập | Mong đợi |
|---|---|
| Quote hợp lệ lần đầu | 1 lần gọi, local success đúng dữ liệu |
| 503 rồi 200 hợp lệ | 2 lần gọi trong budget, local success |
| 503 cả 2 lần | Dừng sau 2 call, lỗi provider; không phí 0 |
| 404 unsupported | 1 call, business result đúng policy |
| 401 key backend sai | 1 call, lỗi tích hợp, không bắt user login lại |
| 429 yêu cầu chờ lâu hơn budget | Không gọi dồn/chờ vượt budget, phản hồi phù hợp |
| Body rỗng/âm/sai schema | Không giả success, không tự retry |
| Hãng treo | Hết giới hạn chờ, không suy ra remote đã dừng |

Đây là kế hoạch kiểm, **chưa có test/call thực tế được chạy** trong lượt soạn. Mock trả object kiểm logic; muốn kiểm HTTP/connector thật cần stub/mock HTTP server với client cấu hình thật. Không cần gọi provider production để tạo lỗi. [Spring WebClient testing](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-testing.html).

## 11. Quan sát vừa đủ và liên hệ AI

Cần biết provider/operation nào, latency, số attempts, nhóm lỗi và correlation/request ID. Không cần log toàn payload, địa chỉ khách hàng, token hay secret để biết call bị timeout.

Model API cũng có các ranh giới này: retry tăng call/chi phí; output có thể sai contract; timeout không chứng minh provider chưa xử lý. Nhưng contract model khác carrier: không tự suy ra idempotency, billing/cancellation nếu provider không cam kết.

## 12. Ghi nhớ và tài liệu

```text
Timeout: không chờ vô hạn; dừng chờ không chứng minh remote chưa làm gì.
Retry: request thêm; cần an toàn, lỗi phù hợp, còn lượt và còn budget.
Mapping: hiểu lỗi provider rồi trả contract local, không forward máy móc.
Fallback: business chấp nhận dữ liệu thay thế; không bịa success.
Kiểm chứng: xem số lần gọi, kết quả và dữ liệu/quyền/secret có bị sai không.
```

- [Spring retrieve/onStatus](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-retrieve.html): xử lý response/lỗi HTTP.
- [Spring synchronous use](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-synchronous.html): boundary MVC.
- [Reactor retry](https://projectreactor.io/docs/core/release/api/reactor/util/retry/RetryBackoffSpec.html): tra filter/backoff/số retry khi code.
- [HTTP idempotency](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2): cơ sở retry thao tác.
- [429/Retry-After](https://www.rfc-editor.org/rfc/rfc6585.html#section-4): giới hạn gọi và gợi ý chờ.
- [Spring testing](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-testing.html): kiểm với stub HTTP.
- Video tìm: `HTTP timeout retry backoff idempotency explained`, `WebClient error handling retry`. Đây là cụm tìm kiếm, không phải video đã xem/kiểm chứng.

Nguồn được mở ngày 28/11/2026; bản online có thể mới hơn app. Không nâng Boot/Java hay sửa POM trong lượt này.

[Làm đề Lesson 02 mới — tư duy rộng](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-28__lesson2-lan2.md) · [Lesson 03: OpenAPI và springdoc](LESSON_03_OPENAPI_SPRINGDOC_CONTRACT.md). Chưa mở đáp án nếu muốn tự làm.
