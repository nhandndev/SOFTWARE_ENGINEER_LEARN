# Lesson 01 · Đọc log để tìm nguyên nhân lỗi trong Spring Boot

> Học khoảng 30–45 phút. Sau bài này, bạn có thể nhìn một request lỗi, chọn chỗ ghi log và giải thích vì sao một dòng log hiện hoặc mất.

## 1. Từ Postman đến console

Giả sử bạn gọi `GET /api/shipping-quote?productId=10&quantity=2`. Controller nhận input và gọi Service. Để tính phí, Service cần đọc giá. Adapter đọc giá gặp timeout, lỗi đi lên và Advice trả HTTP 500 theo hợp đồng của ví dụ.

Client cần status và một thông báo an toàn. Người điều tra cần biết thao tác lỗi lúc nào, ở đâu và vì sao. Đây là một dòng console giả định:

```text
10:12:30 ERROR ApiExceptionHandler - event=shipping_quote_failed productId=10 reason=price_lookup_timeout
```

 **10:12:30** giúp khoanh thời điểm. **ERROR** gợi ý đây là lỗi cần xem. **ApiExceptionHandler** là nơi ghi lại sự kiện. **price_lookup_timeout** là lý do kỹ thuật đã được phân loại. Nơi ghi log và nơi phát sinh lỗi có thể ở hai class khác nhau. Lesson 02 sẽ thêm `requestId` để bạn tìm các dòng của cùng một request.

## 2. Một lời gọi log.info chạy qua đâu?

```mermaid
flowchart LR
    A["Java gọi log.info qua SLF4J"] --> B{"Logback kiểm mức của logger"}
    B -->|Đủ mức| C["Tạo log event"]
    B -->|Dưới ngưỡng| D["Bỏ lời gọi log"]
    C --> E["Appender nhận event"]
    E --> F["Encoder định dạng nội dung"]
    F --> G["Ghi ra console hoặc file"]
```

1. **SLF4J** là API Java bạn gọi. `LoggerFactory.getLogger(ShippingService.class)` thường đặt tên logger theo tên class đầy đủ.
2. **Logback** là phần thực thi mặc định với Spring Boot starters thông thường. Nó dựa trên tên logger và cấu hình để quyết định mức nào được ghi.
3. Khi đủ mức, lời gọi sinh một **log event** có message, level và thông tin liên quan. **Appender** chuyển event tới đích. **Encoder** định dạng nội dung, chẳng hạn text hoặc JSON. [SLF4J Manual](https://www.slf4j.org/manual.html) · [Logback Architecture](https://logback.qos.ch/manual/architecture.html) · [Spring Boot Logging](https://docs.spring.io/spring-boot/reference/features/logging.html)

Đọc hai method dưới đây như hai sự kiện đã xảy ra. Logic tạo và đọc Product sống ở code gọi chúng.

<!-- verify: com/shopcore/logging/SafeProductLog.java -->
```java
package com.shopcore.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SafeProductLog {
    private static final Logger log = LoggerFactory.getLogger(SafeProductLog.class);

    public void created(long productId) {
        log.info("event=product_created productId={}", productId);
    }

    public void details(long productId) {
        log.debug("event=product_lookup productId={}", productId);
    }
}
```

Tên event cố định giúp tìm đúng thao tác. `{}` là vị trí điền tham số. Logger có thể định dạng message khi cần, nhưng Java vẫn tính biểu thức trong lời gọi trước:

```java
log.debug("details={}", buildExpensiveDetails());
```

Nếu hàm này phải serialize object lớn, đặt lời gọi trong `if (log.isDebugEnabled())` để tránh tính khi DEBUG tắt.

## 3. Chọn level theo tác động

| Mức | Khi dùng |
|---|---|
| TRACE | Chi tiết nhỏ nhất trong một đợt điều tra có giới hạn |
| DEBUG | Xem nhánh xử lý, ví dụ rule chọn miễn phí hay tính phí |
| INFO | Sự kiện bình thường đáng lưu để theo dõi |
| WARN | Bất thường đáng theo dõi, ví dụ đọc giá bị chậm nhưng retry phục hồi |
| ERROR | Thao tác thất bại bất ngờ, ví dụ hết retry và không thể báo phí |

Product không tồn tại là kết quả 404 dự kiến, có thể bỏ log riêng hoặc ghi DEBUG khi hữu ích. Lỗi hạ tầng khiến cả thao tác thất bại có thể cần ERROR. Chọn theo tác động và khả năng phục hồi.

### Root INFO mà shipping vẫn hiện DEBUG

```yaml
logging:
  level:
    root: INFO
    com.shopcore.shipping: DEBUG
```

Giả sử appender không lọc thêm. `com.shopcore.shipping.ShippingService` lấy DEBUG từ tên cha gần nhất được cấu hình. `com.shopcore.product.ProductService` không có override thì lấy INFO từ root. Shipping hiện DEBUG và INFO, còn Product chỉ hiện INFO trong hai lời gọi đó. Nếu dòng log bạn mong đợi chưa hiện, xem tên logger, level hiệu lực, rồi đến appender. [Logback Level Inheritance](https://logback.qos.ch/manual/architecture.html)

## 4. Ghi một lỗi ở một chỗ và giữ nguyên nguyên nhân

Adapter ném lỗi → Service cho lỗi đi lên → Advice bắt lỗi MVC và dựng response. Trong ví dụ này, Advice có đủ ngữ cảnh để ghi một stack trace. Nếu cả ba lớp cùng log rồi ném lại, một lỗi thành ba bản sao trong console. Khi cần bọc lỗi, giữ nguyên cause để vẫn thấy nơi phát sinh.

`log.error` chỉ ghi sự kiện. Nếu Service bắt timeout, ghi ERROR rồi trả default và Controller trả 200, hai kết quả đó vẫn có thể xuất hiện cùng lúc. Muốn hợp đồng trả 500 được giữ, xử lý luồng exception và phần dựng response.

## 5. Chọn dữ liệu để điều tra an toàn

| Có thể hữu ích khi được phép | Tránh ghi nguyên văn |
|---|---|
| Event, thời lượng, outcome, mã lỗi phân loại, ID nội bộ cần thiết | Authorization, JWT, mật khẩu, API key, toàn bộ body hoặc prompt có dữ liệu người dùng |

Khi model provider timeout, có thể ghi `event=model_call_failed durationMs=350 outcome=timeout`. Stack trace, message và cause của exception từ driver hoặc provider cũng có thể chứa dữ liệu nhạy cảm. Kiểm những gì được ghi trước khi chuyển log tới kho tập trung. Khi cần debug, ưu tiên bật theo package trong khoảng thời gian điều tra.

## 6. Thử đọc một lần chạy

Dùng lời hoặc endpoint local để đi qua ba case. Một request báo phí thành công, một request tìm Product không có và một request gặp lỗi kỹ thuật. Với mỗi case, nói status dự kiến, level nếu cần ghi và event bạn sẽ tìm. Với timeout, kiểm console có đúng một stack trace và kiểm response có đúng status. Với DEBUG, thử hai package để thấy hiệu lực của cấu hình.

## Tài liệu / video

- Video bổ sung tiếng Anh cho SLF4J và levels, đoạn 04:00–16:58. [Spring Boot Logging Tutorial](https://www.youtube.com/watch?v=tstfPXoH0ME&t=240s)
- [Làm đề Lesson 01](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson1-lan2.md) · [Đáp án và rubric](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson1-lan2__DAPAN.md)
