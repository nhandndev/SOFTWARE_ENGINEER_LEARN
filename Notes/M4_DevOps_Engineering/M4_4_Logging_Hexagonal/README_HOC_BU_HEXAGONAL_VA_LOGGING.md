# M4-4 · Học bù Hexagonal Architecture và Logging

> Dành cho bạn đang học khóa Logging trên web. Hexagonal chưa xuất hiện trong danh sách bài bạn gửi. Với Logging, mục lục chỉ cho biết chủ đề, nên dùng phần B để đối chiếu xem những ý nào đã được dạy.

## A. Hexagonal Architecture qua một tính năng của shopcore

### 1. Đổi nơi lưu giá thì sửa gì?

Giả sử `GET /api/shipping-quote?productId=10&quantity=2` cần đọc đơn giá **250.000đ**. Tổng tiền là **500.000đ**, đủ ngưỡng miễn phí giao hàng. Tuần đầu bạn đọc giá từ Map. Tuần sau bạn đọc từ PostgreSQL qua Spring Data JPA. Quy tắc tính phí vẫn giữ nguyên.

Nếu Service kéo trực tiếp Spring Data Repository, JPA Entity và cách query vào phép tính, đổi nguồn dữ liệu có thể buộc bạn sửa cả nghiệp vụ. Với **Ports & Adapters**, application tự định nghĩa hợp đồng mà nó cần. Adapter ở ngoài triển khai hợp đồng đó cho từng công nghệ. [Bài gốc của Alistair Cockburn](https://alistair.cockburn.us/hexagonal-architecture)

### 2. Đọc hai mũi tên theo hai cách

```mermaid
flowchart LR
    H["HTTP client"] --> W["Controller: adapter vào"]
    W --> I["QuoteShipping: hợp đồng vào"]
    I --> U["Use case tính báo giá"]
    U --> D["Domain: rule phí giao hàng"]
    U --> O["ProductPricePort: hợp đồng đọc giá"]
    O --> P["Map hoặc JPA adapter"]
    P --> S["Nguồn dữ liệu"]
```

Sơ đồ trên là **luồng lúc chạy**. Controller chuyển input và gọi use case. Use case gọi port đọc giá. Java đưa lời gọi đến adapter cụ thể mà Spring đã inject.

**Chiều phụ thuộc trong source** là chuyện của `import` và `implements`. JPA adapter import `ProductPricePort` để triển khai. Use case chỉ dùng interface ở application. Bạn không nên thêm `new JpaProductPriceAdapter(...)` trong use case, vì lúc đó source của use case biết implementation ở ngoài.

| Nằm ở đâu | Tên gợi ý | Trách nhiệm |
|---|---|---|
| Infrastructure, phía vào | `ShippingController` | Đọc query param, gọi use case, tạo HTTP response |
| Application | `QuoteShipping`, `QuoteShippingService` | Cung cấp thao tác báo phí và điều phối đọc giá, tính tổng, gọi domain |
| Application | `ProductPricePort` | Hợp đồng đọc giá mà use case cần |
| Domain | `ShippingFeePolicy` | Quy tắc dưới 500.000đ phí 30.000đ, từ 500.000đ phí 0đ |
| Infrastructure, phía ra | `MapProductPriceAdapter`, `JpaProductPriceAdapter` | Thực hiện việc đọc và chuyển dữ liệu về đúng kiểu port yêu cầu |
| Infrastructure, cấu hình | `ShippingConfiguration` | Nối use case với implementation được chọn |

### 3. Đọc một mẩu Java ở ranh giới application

Đây là cấu trúc minh họa. `ShippingFeePolicy` thuộc domain, còn hai interface và service bên dưới thuộc application.

```java
interface QuoteShipping {
    BigDecimal quote(long productId, int quantity);
}

interface ProductPricePort {
    Optional<BigDecimal> findPrice(long productId);
}

final class QuoteShippingService implements QuoteShipping {
    private final ProductPricePort prices;
    private final ShippingFeePolicy policy;

    QuoteShippingService(ProductPricePort prices, ShippingFeePolicy policy) {
        this.prices = prices;
        this.policy = policy;
    }

    @Override
    public BigDecimal quote(long productId, int quantity) {
        if (productId <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Invalid quote input");
        }
        BigDecimal unitPrice = prices.findPrice(productId)
                .orElseThrow(() -> new ProductMissingException(productId));
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return policy.fee(subtotal);
    }
}
```

`QuoteShipping` là **inbound port** vì bên ngoài gọi vào ứng dụng qua thao tác này. `ProductPricePort` là **outbound port** vì application dùng nó để lấy dữ liệu từ bên ngoài. “Port” ở đây là hợp đồng gọi hàm. HTTP Controller và repository Spring Data là chi tiết được xử lý ở phía adapter.

Với input `10, 2`, adapter trả **250.000**. Use case nhân số lượng và gửi **500.000** cho domain. Domain trả **0**. Controller ánh xạ kết quả thành response. Nếu gọi từ CLI trong tương lai, CLI có thể gọi cùng inbound port mà vẫn dùng đúng rule.

### 4. Tình huống đổi Map sang JPA và nhánh lỗi

- **Đổi dữ liệu:** viết JPA adapter triển khai cùng port, lấy giá từ entity rồi trả `BigDecimal`, cấu hình Spring inject adapter mới. Use case và domain giữ cách tính khi hợp đồng của port còn tương thích. Nếu cả hai adapter cùng được đăng ký, chọn rõ implementation cần inject.
- **Product không tồn tại:** port trả `Optional.empty()` theo hợp đồng, use case báo `ProductMissingException`, phía HTTP ánh xạ sang 404. Input sai có thể được ánh xạ sang 400 theo hợp đồng API.
- **PostgreSQL timeout:** đọc giá thất bại. Đừng chuyển timeout thành `Optional.empty()`, vì như vậy client nhận 404 sai ý nghĩa. Để lỗi kỹ thuật đi qua cơ chế xử lý thích hợp, chẳng hạn 500 hoặc 503 tùy contract, và ghi log một lần ở nơi có đủ ngữ cảnh.
- **Cách kiểm nhanh:** cung cấp một port giả trả 250.000đ để kiểm use case tính đúng. Kiểm JPA adapter riêng với DB thử nghiệm khi cần xác nhận mapping/query.

Nếu thay tên folder mà application vẫn import JPA Entity, `JpaRepository` hoặc `ResponseEntity`, hãy xem lại ranh giới. Ví dụ này cần đúng những ranh giới đã có lý do thay đổi. Bạn có thể đọc bản code đầy đủ với Controller, adapter và Spring wiring trong [Lesson 04](LESSON_04_HEXAGONAL_PORTS_ADAPTERS.md).

## B. Những điểm cần đối chiếu sau khóa Logging

### Bản ngắn của Lesson 07 và 08 trên web

**Lesson 07 · MDC giúp tìm các dòng log của cùng một request.** Bạn gửi request tính phí giao hàng, Filter gắn ID `A`. Trong luồng đồng bộ, Filter, Service và nơi xử lý lỗi dùng cùng thread, nên logger ở các lớp đó đọc được cùng ID từ MDC. MDC là một map nhỏ gắn với thread đang xử lý. Logback cần cấu hình để in giá trị đó, ví dụ `%X{requestId}` với text log. [Logback MDC](https://logback.qos.ch/manual/mdc.html)

```text
INFO  requestId=A quote_started
INFO  requestId=B quote_completed
ERROR requestId=A price_lookup_timeout
```

Tìm `requestId=A` để đọc riêng luồng lỗi. `X-Request-ID: A` trong response là cách đưa cùng mã cho người gọi để họ báo lại. Filter chủ động đặt cả header và MDC.

```java
MDC.put("requestId", id);
try {
    chain.doFilter(request, response);
} finally {
    MDC.remove("requestId");
}
```

Ví dụ trên giả sử thread chưa có key `requestId` trước khi vào Filter. Khi xử lý xong A, Tomcat có thể dùng lại thread cho B. `finally` dọn ID A kể cả khi xảy ra lỗi. Nếu thread từng có ID của một phạm vi bao ngoài, lưu rồi khôi phục ID đó. Nếu công việc sang thread khác, ID cần được truyền theo nếu bạn muốn log của worker cũng có ID. Chi tiết triển khai có thể xem sau.

Trong bài này, **request ID** dùng để tìm một lượt HTTP. **Correlation ID** có thể dùng chung cho nhiều lượt thuộc cùng một tác vụ, ví dụ một lần checkout đi qua hai dịch vụ. Cách đặt tên và truyền ID phụ thuộc vào hệ thống.

**Lesson 08 · Dùng log để điều tra lỗi thật.** Khi nguồn giá timeout, log có thể ghi `ERROR requestId=A event=price_lookup_failed durationMs=300`. Trong ví dụ, một nơi xử lý lỗi ghi stack trace và trả thông báo an toàn cho client. Giữ cause khi bọc lỗi. Khi request thành công, chỉ ghi `INFO` nếu sự kiện đáng theo dõi. Dùng `DEBUG` cho chi tiết điều tra, bật theo package khi cần. Tránh đưa token, mật khẩu hoặc cả body vào log. [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html)

**Tập đọc thay vì học thuộc.** Giả sử A trả 500 và B trả 200. Lấy ID từ response A, lọc log theo ID đó và tìm đúng event timeout. Nếu B mang nhầm ID A, kiểm `finally`. Nếu A có header nhưng console thiếu ID, kiểm MDC đang có key hay chưa và pattern có in key đó không. Khi dùng JSON, kiểm ID và thời lượng xuất thành các field riêng.

Muốn tự kiểm nhanh, làm **câu 5–8** trong [đề học bù](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__hoc-bu-lan1.md) và dùng [rubric](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__hoc-bu-lan1__DAPAN.md) để đối chiếu.

### 1. JSON log phải có field để lọc

Trong Spring Boot, với cấu hình logging mặc định hỗ trợ structured logging, bạn có thể dùng dạng Logstash cho console:

```yaml
logging:
  structured:
    format:
      console: logstash
```

Kết quả minh họa dưới đây rút gọn field mặc định. `durationMs` là số nên có thể lọc theo khoảng. Một message chứa chuỗi “durationMs=320” chỉ là chuỗi nếu công cụ chưa parse nó thành field.

```json
{"level":"ERROR","message":"Shipping quote failed","event":"shipping_quote_failed","requestId":"demo-A","durationMs":320}
```

Filter đặt `requestId` vào **MDC** để dùng chung qua nhiều event trên thread. `event` và `durationMs` thuộc **lần ghi cụ thể**, có thể thêm bằng SLF4J fluent API. Log đi ra console hoặc file. HTTP JSON do Controller trả cho client theo hợp đồng API. Muốn tìm log của nhiều instance tập trung, bạn cần nơi thu thập và tra cứu log. [Spring Boot Structured Logging](https://docs.spring.io/spring-boot/reference/features/logging.html#features.logging.structured) · [Lesson 03 chi tiết](LESSON_03_STRUCTURED_JSON_LOGGING.md)

### 2. Biết ID biến mất ở khâu nào

```text
Filter sinh hoặc chọn ID → đặt MDC và header → Security/MVC/Service ghi log
→ encoder xuất field → Filter dọn MDC khi rời chain
```

| Dấu hiệu | Kiểm trước |
|---|---|
| Header có ID, text log thiếu ID | Kiểm MDC tại nơi log và pattern `%X{requestId}` |
| 200 có ID, log 401 thiếu ID | Request ID Filter có bao quanh Security ở lần xử lý đó không? |
| Service có ID, executor thiếu ID | Context theo thread. Chụp context cần thiết lúc submit, đặt trong worker rồi khôi phục qua `finally` |
| Request B thấy ID của A | Kiểm cleanup trong `finally`, đặc biệt khi A ném lỗi và thread được dùng lại |

Nếu scope bên ngoài có ID trước đó, khôi phục giá trị cũ. Nếu chưa có, remove đúng key. Scene async, ERROR dispatch và tracing qua nhiều service cần cấu hình riêng. [Logback MDC](https://logback.qos.ch/manual/mdc.html) · [Lesson 02 chi tiết](LESSON_02_REQUEST_ID_MDC_FILTER.md)

### 3. Một lỗi đủ thông tin, đủ an toàn

Đặt một nơi chịu trách nhiệm ghi stack trace, ví dụ Advice khi nó xử lý lỗi MVC và trả 500. Giữ `cause` nếu bọc exception. Có thể ghi `requestId`, event, mã lỗi phân loại và thời lượng. Tránh ghi nguyên JWT, Authorization header, mật khẩu, API key hoặc prompt/body chứa dữ liệu người dùng. Exception message cũng cần xem xét nếu nó đến từ nguồn bên ngoài.

Khi kiểm thực tế, gọi một request thành công và một request lỗi. Đối chiếu status với contract, tìm đúng ID từ response, đọc số event lỗi của cùng request và xem JSON có field cần lọc hay chưa. Nếu khóa web đã cho bạn làm được các bước này, dành phần học thêm cho Hexagonal.

## C. Tự kiểm

Hãy thử giải thích bằng lời đường đi của `GET /api/shipping-quote` khi cấu hình JPA hoạt động. Sau đó giả sử DB timeout, kể nơi ánh xạ lỗi HTTP, nơi log và cách lọc đúng request. Chỉ cần lập luận hoặc pseudocode cho đề dưới đây.

- [Đề ôn tư duy](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__hoc-bu-lan1.md)
- [Đáp án và rubric](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__hoc-bu-lan1__DAPAN.md)
