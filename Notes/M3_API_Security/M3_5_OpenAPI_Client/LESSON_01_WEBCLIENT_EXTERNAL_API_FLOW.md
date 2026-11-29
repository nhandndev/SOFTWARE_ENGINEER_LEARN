# M3-5 · Lesson 01 — Backend gọi external API: hiểu luồng trước khi thêm thư viện

> Viết lại ngày 25/11/2026. Học khoảng 90–120 phút, có thể chia hai buổi. Bài chi tiết để học và tra cứu; đề kiểm tra khả năng giải thích, đọc code và quyết định, không bắt thuộc operator hoặc imports.

**Học xong:** theo dấu được một request đi qua hai hệ thống; đặt HTTP client, DTO và credential đúng chỗ; giải thích được `Mono`, `.block()`, giới hạn chờ và rủi ro khi mạng lỗi. Module tên OpenAPI & Client; **Lesson 01 học nhánh Client**, Lesson 03 mới đi vào OpenAPI/springdoc. Không đồng nhất hai công cụ này.

Đây là tài liệu soạn sẵn theo yêu cầu. Không xác nhận đã học xong, không đổi tiến độ và không sửa code/POM của `shopcore`. Project hiện khai báo Spring Boot **4.1.1**, Java **21**, server **Spring MVC**. Không nâng phiên bản theo trang tài liệu `current`.

## 1. Bài toán: shopcore không tự biết phí giao hàng

Frontend muốn hiện phí giao hàng trước khi người mua đặt đơn. Nó gọi API của `shopcore`. Nhưng phí do hãng vận chuyển quyết định, nên Service phải hỏi API của hãng.

Trong request thứ nhất, `shopcore` là **server** nhận yêu cầu. Trong request thứ hai, chính `shopcore` là **HTTP client** gửi yêu cầu. Vai trò phụ thuộc vào phía đang giao tiếp; backend không chỉ làm server.

```mermaid
sequenceDiagram
    participant F as Frontend
    participant C as ShippingController
    participant S as ShippingService
    participant H as CarrierClient
    participant P as Carrier API
    F->>C: HTTP A: xin phí vận chuyển
    C->>S: input đã được kiểm tra
    S->>H: lấy báo giá
    H->>P: HTTP B: GET /v1/quotes + X-Api-Key
    P-->>H: status + JSON của carrier
    H-->>S: CarrierQuote hoặc lỗi
    S-->>C: ShippingQuoteResponse hoặc lỗi nghiệp vụ
    C-->>F: status + JSON của shopcore
```

**Đọc sơ đồ theo trách nhiệm:** Controller xử lý hợp đồng HTTP A; Service điều phối nghiệp vụ; CarrierClient xử lý hợp đồng HTTP B. Sau khi HTTP B hoàn tất, shopcore vẫn phải quyết định response nào phù hợp cho HTTP A.

Vì vậy, provider trả `401` không tự động có nghĩa frontend phải đăng nhập lại. Có thể provider đang từ chối API key của backend. Hai response thuộc hai cuộc giao tiếp khác nhau.

**Repository ở đâu?** Chỉ thêm khi cần đọc/ghi dữ liệu local, ví dụ lấy địa chỉ giao hàng đã lưu. Tính phí từ query và kết quả provider có thể không cần Repository. Không tạo Repository giả chỉ để mọi đường đi đều đủ ba tầng. Cũng không nhét HTTP vào JPA Repository: lỗi mạng, credential và schema remote khác trách nhiệm truy cập DB local.

## 2. Chốt một hợp đồng cụ thể trước khi đọc code

Carrier dưới đây là **provider giả định để học**, không phải dịch vụ đang hoạt động. `carrier.example` không phải địa chỉ để chạy thử.

### Request và response của shopcore

```http
GET /api/shipping/quote?postalCode=700000&weightGrams=500
Authorization: Bearer <shopcore-access-token>
```

Policy bài học: `postalCode` là đúng 6 chữ số; `weightGrams` là số nguyên từ 1 đến 30000. Giả sử route đã được bảo vệ và input được validate đúng trước khi gọi client. Sai input trả 400, không gọi carrier. Chưa triển khai validator/Security trong snippet này.

Response thành công:

```json
{"fee":25000,"currency":"VND","provider":"demo-carrier"}
```

### Request và response của provider

```http
GET /v1/quotes?postalCode=700000&weightGrams=500
Host: carrier.example
X-Api-Key: <backend-provider-key>
```

```json
{"amount":25000,"currency":"VND"}
```

Hợp đồng provider cho bài này: amount không âm, currency phải là `VND`; 404 nghĩa khu vực chưa hỗ trợ; 401 nghĩa credential backend không hợp lệ. Ý nghĩa 404/401 phải đọc từ hợp đồng từng provider, không áp đại cho mọi API.

Ví dụ success dùng body trực tiếp. Nếu app thật dùng `ApiResponse<ShippingQuoteResponse>`, runtime và OpenAPI phải cùng mô tả wrapper đó. Bài không tự chuyển cấu trúc response đã có trong project.

## 3. Chọn HTTP client và phân biệt với OpenAPI

| Thành phần | Việc chính | Không tự giải quyết |
|---|---|---|
| WebClient | Gửi HTTP outbound, xử lý response bằng API reactive | Đúng nghiệp vụ, retry an toàn, xác thực user inbound |
| OpenFeign | Khai báo client qua interface/annotations | Mất mạng, hợp đồng sai, quản lý tương thích dependency |
| RestClient | HTTP client theo phong cách imperative, hợp với luồng đồng bộ | Policy lỗi và timeout của hệ thống |
| OpenAPI | Mô tả hợp đồng HTTP cho người/công cụ đọc | Tự gọi provider hoặc tự cưỡng chế bảo mật runtime |

Về vai trò tài liệu hợp đồng, xem [giải thích của OpenAPI Initiative](https://learn.openapis.org/specification/). Bài này chưa yêu cầu viết specification hoặc sinh client từ specification.

Roadmap yêu cầu chọn WebClient hoặc OpenFeign; bộ bài **giữ WebClient** để đi xuyên bốn lesson. Không phải WebClient luôn tốt hơn. Với một ứng dụng MVC chỉ gọi đồng bộ, RestClient cũng là lựa chọn hợp lý; ta không đổi nhánh giữa bài chỉ để học thêm thư viện. [Spring mô tả các lựa chọn client và cách cấu hình trong Boot](https://docs.spring.io/spring-boot/reference/io/rest-client.html).

**Dùng WebClient không có nghĩa đổi server sang WebFlux.** MVC vẫn nhận request trên servlet stack; WebClient là công cụ gọi ra ngoài. Tính chất của client và mô hình xử lý inbound là hai quyết định khác nhau. WebClient còn cần transport thực sự như JDK HttpClient hoặc Reactor Netty. [Spring WebClient](https://docs.spring.io/spring-framework/reference/web/webflux-webclient.html).

Khi thực hành với Boot 4, starter client có thể dùng:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webclient</artifactId>
</dependency>
```

Để Boot BOM quản lý version; giữ starter MVC hiện có. Đoạn dependency này là hướng dẫn cho lần thực hành, **chưa được thêm vào POM của bạn**. Không lấy tên starter/version từ tutorial Boot 2/3 rồi ghép tùy ý vào Boot 4.

OpenFeign vẫn có thể được dùng trong hệ thống phù hợp; dự án Spring Cloud OpenFeign hiện tập trung bảo trì và hướng người dùng mới tới HTTP Service Clients. Chỉ cần biết để chọn công cụ, chưa học thêm framework trong Lesson 01. [Nguồn chính thức](https://docs.spring.io/spring-cloud-openfeign/reference/).

## 4. Đặt URL và credential ở biên tích hợp

```yaml
integrations:
  carrier:
    base-url: https://carrier.example
    api-key: ${CARRIER_API_KEY}
```

Base URL do phía server quản lý; secret lấy từ môi trường hoặc kho secret phù hợp. Trong bài, frontend chỉ được gửi postalCode và weightGrams, không được quyết định server sẽ gọi host nào.

Nếu cho user gửi `url=http://internal-service/...` rồi backend gọi, user có thể lợi dụng quyền truy cập mạng của backend để chạm dịch vụ nội bộ: đây là nguy cơ **SSRF**. Encode query không sửa được lỗi cho phép chọn host tùy ý. CORS của trình duyệt cũng không phải cơ chế bảo vệ outbound request từ backend. [OWASP hướng dẫn kiểm soát đích gọi và redirect khi chống SSRF](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html).

Credential của HTTP A và B độc lập:

- JWT frontend chứng minh quyền truy cập shopcore, theo issuer/audience và policy của shopcore.
- X-Api-Key là credential shopcore dùng với carrier. Không lấy nguyên Authorization/cookie inbound rồi forward sang domain khác.
- Delegation token có thể tồn tại trong thiết kế khác, nhưng cần hợp đồng rõ; không suy ra từ việc cả hai bên dùng HTTP.
- Không hard-code secret, log toàn bộ header hoặc đưa raw provider error chứa credential cho frontend.

## 5. Cấu hình client: mỗi giới hạn bảo vệ một việc

Đọc đoạn sau để hiểu ý nghĩa cấu hình; không cần thuộc imports. Khi có starter tương thích, Spring Boot cung cấp builder để inject. Dùng bản clone để cấu hình carrier mà không vô tình sửa cấu hình cho client khác. [Boot WebClient customization](https://docs.spring.io/spring-boot/reference/io/rest-client.html#io.rest-client.webclient.customization).

```java
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.JdkClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class CarrierConfiguration {
    @Bean(destroyMethod = "close")
    HttpClient carrierTransport() {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(300))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    @Bean
    WebClient carrierWebClient(
            WebClient.Builder builder,
            @Qualifier("carrierTransport") HttpClient transport,
            @Value("${integrations.carrier.base-url}") String baseUrl,
            @Value("${integrations.carrier.api-key}") String apiKey) {
        return builder.clone()
                .baseUrl(baseUrl)
                .clientConnector(new JdkClientHttpConnector(transport))
                .defaultHeader("X-Api-Key", apiKey)
                .codecs(c -> c.defaultCodecs().maxInMemorySize(64 * 1024))
                .build();
    }
}
```

| Cấu hình | Hiểu đúng |
|---|---|
| Dùng lại client bean | Tái sử dụng cấu hình/resources; không new client cho từng request |
| Connect timeout 300 ms | Giới hạn bước thiết lập kết nối khi cần kết nối mới; không giới hạn toàn bộ thời gian đọc body |
| Redirect NEVER | Không tự theo redirect; giảm nguy cơ đi sang host khác mang theo credential. Không thay thế kiểm soát host/network |
| Buffer 64 KiB | Giới hạn lượng body được codec gom trong RAM khi decode; không phải timeout hoặc giới hạn response frontend |
| Bean transport có close | Quản lý vòng đời transport khi context đóng; không phải đóng client sau mỗi call |

Các con số là **policy minh họa**, không phải cấu hình chuẩn cho mọi mạng/provider. HTTPS vẫn kiểm chứng certificate; không dùng trust-all để xử lý lỗi TLS. Cách cấu hình transport và buffer có thể xem ở [Spring WebClient configuration](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-builder.html); nghĩa connect timeout/redirect xem ở [JDK 21 HttpClient.Builder](https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.Builder.html).

## 6. DTO provider: decode thành công chưa phải dữ liệu hợp lệ

```java
import java.math.BigDecimal;

public class CarrierQuote {
    private BigDecimal amount;
    private String currency;

    public CarrierQuote() {}
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
```

DTO dùng class, phù hợp style hiện tại; có thể dùng Lombok tương đương khi thực hành. BigDecimal biểu diễn giá trị thập phân phù hợp hơn double cho tiền. Điều đó không tự giải quyết đơn vị tiền, rounding hoặc currency; vẫn cần hợp đồng cụ thể.

No-args/setter hỗ trợ JSON decoder gán dữ liệu vào object. Nhưng JSON `{}` có thể vẫn decode thành object với hai field null. Provider trả 200 chỉ chứng minh status HTTP, không chứng minh đủ field hoặc báo giá hợp lệ. Annotation tài liệu cũng không tự kiểm chứng JSON nhận từ provider.

Tách hai DTO để bảo vệ API local:

```text
CarrierQuote.amount        → ShippingQuoteResponse.fee
CarrierQuote.currency      → ShippingQuoteResponse.currency
Cấu hình nhận diện carrier → ShippingQuoteResponse.provider
```

Client/adapter decode hợp đồng provider; Service hoặc mapper chuyển sang hợp đồng local. Nếu provider đổi field amount thành totalFee, sửa DTO/adapter tương ứng, **miễn là vẫn khôi phục được đúng nghĩa dữ liệu**; không bắt frontend đổi theo chỉ vì tên field remote đổi. Không dùng JPA Entity làm provider DTO để tiết kiệm một class.

## 7. Đọc một call WebClient và biết khi nào nó thực sự chạy

Đây là client minh họa cho luồng **đồng bộ MVC**, có giới hạn chờ và kiểm response cơ bản. Nó chưa phải client hoàn chỉnh cho production: error mapping và policy chi tiết ở Lesson 02.

```java
import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class CarrierClient {
    private final WebClient webClient;

    public CarrierClient(@Qualifier("carrierWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<CarrierQuote> prepareQuote(String postalCode, int weightGrams) {
        return webClient.get()
                .uri(b -> b.path("/v1/quotes")
                        .queryParam("postalCode", postalCode)
                        .queryParam("weightGrams", weightGrams)
                        .build())
                .retrieve()
                .bodyToMono(CarrierQuote.class);
    }

    public CarrierQuote getQuote(String postalCode, int weightGrams) {
        CarrierQuote quote = prepareQuote(postalCode, weightGrams)
                .block(Duration.ofMillis(1200));
        if (quote == null || quote.getAmount() == null
                || quote.getAmount().signum() < 0
                || !"VND".equals(quote.getCurrency())) {
            throw new IllegalStateException("Invalid carrier quote");
        }
        return quote;
    }
}
```

### 7.1 Từng bước đổi dạng dữ liệu thế nào?

| Biểu thức | Ý nghĩa |
|---|---|
| `get()` | Chọn method outbound. Inbound GET không tự buộc outbound cũng GET |
| `uri(...)` | Xây path/query trên base URL được quản lý |
| `retrieve()` | Khai báo cách lấy response; mặc định 4xx/5xx đi vào nhánh lỗi |
| `bodyToMono(CarrierQuote.class)` | Tạo pipeline mô tả cách decode body thành tối đa một CarrierQuote |
| `block(1200 ms)` | Subscribe pipeline và chờ kết quả trên thread gọi, tối đa khoảng chờ đã đặt |
| Kiểm `quote` và các field | Chặn response rỗng/sai contract trước khi Service trả báo giá thành công |

Đừng hiểu `Mono<CarrierQuote>` là một CarrierQuote đã có sẵn. Nó biểu diễn một quá trình có thể phát ra một kết quả, hoàn tất không có giá trị, hoặc lỗi. Với pipeline WebClient thông thường này, chỉ gán biến Mono rồi bỏ đó thì **chưa có subscription để thực thi call**. Không khái quát thành “mọi Mono trong mọi chương trình đều lazy”. [Reactor Mono API](https://projectreactor.io/docs/core/release/api/reactor/core/publisher/Mono.html).

### 7.2 Ba đoạn trông gần giống nhưng khác bản chất

```java
Mono<CarrierQuote> pending = carrierClient.prepareQuote("700000", 500);
// Mới chuẩn bị pipeline, chưa chờ được một báo giá.
```

```java
CarrierQuote quote = carrierClient.getQuote("700000", 500);
// Ở boundary MVC đồng bộ: chờ kết quả hoặc nhận lỗi.
```

```java
carrierClient.prepareQuote("700000", 500).subscribe();
// Nếu Controller ngay sau đó trả 200 "đã có báo giá": kết luận sai.
// subscribe thủ công không bảo đảm kết quả đã về trước response.
```

Nếu xây endpoint reactive và return pipeline đúng cho framework, framework có thể subscribe thay bạn. Đó là một mô hình khác, không phải lý do thêm `subscribe()` thủ công vào MVC để tránh chờ.

### 7.3 Nonblocking client không làm request MVC hết phải chờ

Transport có thể xử lý network không blocking theo cách của nó. Nhưng khi gọi `.block()`, **thread thực hiện lời gọi vẫn chờ**. Với MVC đồng bộ, đây có thể là lựa chọn có chủ đích để giữ luồng dễ hiểu. Không tuyên bố toàn bộ request nonblocking và không đưa `.block()` lên reactive event loop.

Nếu nhiều request cùng chờ provider lâu, khả năng phục vụ vẫn bị ảnh hưởng bởi tài nguyên chờ và giới hạn concurrency. Đổi tên thư viện không thay thế deadline hoặc thiết kế chịu tải. [Spring synchronous use](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-synchronous.html).

## 8. Khi lỗi xảy ra: shopcore vẫn chịu trách nhiệm với frontend

`retrieve()` mặc định biến 4xx/5xx thành lỗi, thường là WebClientResponseException hoặc subclass. Nó không tự biết 404 của carrier có nghĩa “khu vực chưa hỗ trợ”, và không tự đổi lỗi đó sang contract nghiệp vụ của shopcore. [Spring retrieve](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-retrieve.html).

| Tình huống | Kết luận đúng trong bài |
|---|---|
| 200 với amount 25000, currency VND | Có thể map sang response success của local |
| 200 với `{}` hoặc amount âm | Response không đạt contract; không trả success với fee=0 |
| 200/204 nhưng không có quote | Empty không tự là miễn phí hoặc khu vực không hỗ trợ |
| Provider 401 do API key backend sai | Điều tra credential tích hợp; không buộc frontend đăng nhập lại |
| Provider 404 theo hợp đồng đã cho | Có thể map sang local 422 cho khu vực chưa hỗ trợ |
| Provider kết nối xong rồi treo | Connect timeout không đủ; call vẫn cần giới hạn chờ tổng phù hợp |

Policy xuyên bộ bài: lỗi provider/response không hợp lệ → local 502; quá hạn → 504; provider quota 429 → local 503. Đây là **quyết định của bài**, không phải Spring/HTTP tự áp cho mọi app. Cần error mapping để triển khai những status ấy; snippet trên chưa thực hiện phần đó. `IllegalStateException` chỉ là chỗ đánh dấu response sai khi đọc luồng, không thay AppException/ErrorCode đã có của `shopcore`.

`block(Duration)` giới hạn thời gian người gọi chờ pipeline ở boundary này; hết hạn phát sinh lỗi và cancellation được yêu cầu. Nó **không bảo đảm provider đã dừng hoặc chưa thực hiện tác vụ**, cũng không bao cả validation, DB và serialization inbound. Không dùng riêng con số connect timeout làm “SLA toàn API”.

## 9. Transaction local không điều khiển được hệ thống remote

Giả sử mở JPA transaction, đọc đơn, gọi API payment mất 5 giây rồi mới commit. Sau khi đã truy cập DB, transaction có thể giữ connection/lock lâu trong khi không làm việc với DB. Rủi ro không chỉ là một request chậm, mà còn là các request khác phải đợi tài nguyên.

Với báo giá chỉ cần input và carrier, không thêm transaction JPA cho có. Nếu nghiệp vụ cần DB ở nhiều bước, phải thiết kế khoảng transaction ngắn và kiểm tra lại dữ liệu/phiên bản khi ghi; không tách transaction máy móc rồi giả định dữ liệu không thay đổi.

Với payment, hãy theo thời gian:

```text
1. shopcore gửi yêu cầu thu tiền.
2. Provider thu tiền thành công.
3. Response bị mất trên đường về.
4. shopcore timeout và rollback DB local.
```

Sau bước 4, tiền **có thể vẫn đã bị thu**. Rollback DB chỉ tác động phần DB trong transaction local. Tự retry một payment mới có thể thu lần hai. Cần hợp đồng idempotency phù hợp, lưu/truy vết mã tác vụ và đối soát trạng thái; compensation khi nghiệp vụ cần. Lesson 01 chỉ yêu cầu hiểu ranh giới, không yêu cầu dựng Saga hoặc học hết cơ chế retry của Lesson 02.

## 10. Cách tự kiểm và phần học tiếp

Trước khi làm đề, thử nói lại bằng lời của bạn:

1. Vì sao một response 401 từ carrier không tự trở thành 401 cho frontend?
2. Khi dòng cuối là `bodyToMono(...)`, bạn đang có báo giá hay mô tả cách lấy báo giá?
3. Vì sao JSON decode được nhưng vẫn chưa được trả 200 cho frontend?
4. Nếu carrier timeout, bạn biết chắc điều gì về kết quả bên remote, và điều gì còn chưa biết?

Khi thực hành sau này, dùng provider/stub thật có kiểm soát để kiểm happy path, 200 body thiếu field, empty body, 401, kết nối chậm và body chậm. Bài này **chưa xác nhận đã chạy các ca đó trong shopcore**. Không gọi host `.example` để chứng minh đã hoàn tất.

Lesson 02 triển khai sâu timeout/retry/error mapping. Lesson 03 mô tả API bằng OpenAPI/springdoc. Lesson 04 kiểm Bearer scheme và export so với runtime. Đọc được bài không đồng nghĩa deliverable module đã được merge.

[Làm đề Lesson 01 hiện hành — tư duy rộng, không cần quá sâu](../../../Exams/de-kiem-tra/M3-5-openapi-client__2026-11-25__lesson1-lan3.md) · [Lesson 02](LESSON_02_TIMEOUT_RETRY_ERROR_MAPPING.md). Đề lần 3 không bắt thuộc các chi tiết operator/thread/buffer trong bài. Chưa mở file đáp án nếu muốn tự làm.
