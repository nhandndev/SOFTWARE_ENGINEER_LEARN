# Lesson 02 · Theo requestId từ Filter đến log

> Học khoảng 30–45 phút. Bạn sẽ đọc được vòng đời của `requestId`, tìm nguyên nhân khi log mất ID và biết vì sao Tomcat dùng lại thread thì phải dọn MDC.

## 1. Hai người gọi API, log xen nhau

Ở Lesson 01, một request báo phí trả 500 vì đọc giá timeout. Giờ có hai request cùng chạy. Nhìn timestamp thôi sẽ khó biết dòng nào đi chung với lỗi nào.

```text
10:12:30.010 INFO  requestId=A event=quote_started productId=10
10:12:30.011 INFO  requestId=B event=quote_started productId=20
10:12:30.013 INFO  requestId=B event=quote_completed
10:12:30.020 ERROR requestId=A event=price_lookup_timeout
```

Nếu Postman nhận `X-Request-ID: A`, bạn tìm `requestId=A` để lần từ lúc bắt đầu đến timeout. Cùng một ID có thể xuất hiện ở header và log vì ứng dụng chủ động dùng nó ở cả hai nơi.

| Thứ | Nằm ở đâu | Dùng làm gì |
|---|---|---|
| `X-Request-ID` | HTTP header | Trao mã đối chiếu với người gọi |
| `requestId` | Một key trong MDC | Đính mã vào event do thread hiện tại ghi |
| `%X{requestId}` | Pattern của Logback cho text log | Lấy key từ log event và in ra console |

**MDC** là nơi gắn một số cặp key/value ngắn cho ngữ cảnh ghi log theo thread. Sau `MDC.put("requestId", "A")`, Controller, Service và Advice có thể ghi log cùng ID nếu chúng chạy đồng bộ trên thread đó. Để thấy ID trong text log, pattern cần in key tương ứng. [Logback MDC](https://logback.qos.ch/manual/mdc.html)

## 2. Filter giữ ID trong phạm vi chain

```mermaid
sequenceDiagram
    participant C as Client
    participant F as RequestIdFilter
    participant S as Security và MVC
    participant L as Logback
    C->>F: Gửi request
    F->>F: Chọn ID và đặt vào MDC
    F->>F: Đặt X-Request-ID trên response
    F->>S: chain.doFilter
    S->>L: Ghi log khi MDC vẫn có ID
    S-->>F: Trả về hoặc ném lỗi
    F->>F: finally dọn hoặc khôi phục ID cũ
    F-->>C: Kết thúc lần xử lý
```

Đọc sơ đồ qua ba thời điểm. **Trước chain**, filter chọn ID, lưu giá trị MDC cũ rồi đặt giá trị mới. **Trong chain**, component xử lý request ghi log và Logback đọc context khi tạo event. **Khi thoát chain**, `finally` chạy cả lúc thành công lẫn khi có exception.

Giả sử thread T1 chạy request A rồi được trả về pool. Nếu A ném lỗi và cleanup chỉ nằm sau `chain.doFilter`, Java bỏ qua đoạn cleanup. Lần sau code trên T1 có thể đọc nhầm ID A. Dùng `finally` và dọn đúng key. Nếu scope bên ngoài đã có giá trị `requestId`, khôi phục giá trị đó. Các key khác của thành phần khác có thể tiếp tục tồn tại.

## 3. Đọc Filter mẫu

Chính sách của ví dụ: nhận ID từ client nếu có **đúng một giá trị**, gồm 1–64 ký tự chữ ASCII, số, gạch ngang hoặc gạch dưới. Thiếu, không hợp lệ hoặc có nhiều giá trị thì sinh UUID mới. Bên public có thể chọn luôn sinh ID phía server hoặc chỉ dùng ID được cấp bởi proxy tin cậy. Client có thể cố ý tái sử dụng ID hợp lệ nên quyền truy cập và danh tính vẫn lấy từ cơ chế xác thực.

<!-- verify: com/shopcore/logging/RequestIdFilter.java -->
```java
package com.shopcore.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

public class RequestIdFilter extends OncePerRequestFilter {
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String previous = MDC.get("requestId");
        String requestId = resolveId(request);
        MDC.put("requestId", requestId);
        try {
            response.setHeader("X-Request-ID", requestId);
            chain.doFilter(request, response);
        } finally {
            if (previous == null) {
                MDC.remove("requestId");
            } else {
                MDC.put("requestId", previous);
            }
        }
    }

    private String resolveId(HttpServletRequest request) {
        List<String> values = Collections.list(request.getHeaders("X-Request-ID"));
        if (values.size() == 1 && SAFE_ID.matcher(values.getFirst()).matches()) {
            return values.getFirst();
        }
        return UUID.randomUUID().toString();
    }
}
```

- `resolveId` chọn ID sạch để dùng trong log và response header. Bỏ giá trị bị từ chối thay vì ghi lại nguyên văn.
- `MDC.put` chạy trước chain. Nếu Advice xử lý lỗi MVC ngay trong chain, nó vẫn thấy ID.
- `finally` quản lý vòng đời của MDC. Exception chưa được downstream xử lý vẫn có thể đi lên container.

### Đăng ký và xem thứ tự

<!-- verify: com/shopcore/logging/RequestIdFilterConfiguration.java -->
```java
package com.shopcore.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
public class RequestIdFilterConfiguration {
    @Bean
    FilterRegistrationBean<RequestIdFilter> requestIdFilterRegistration() {
        var registration = new FilterRegistrationBean<>(new RequestIdFilter());
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
```

Ví dụ đăng ký ở servlet chain một lần. Mục đích của order này là để Filter chạy trước Spring Security với cấu hình Boot servlet mặc định. Nếu dự án có cấu hình riêng, hãy kiểm tra thứ tự thực tế. Muốn thử bằng tay, gọi endpoint bảo vệ khi thiếu token rồi xem **log của nơi trả 401** có ID hay chưa.

## 4. Mất ID thì kiểm ở đâu?

| Hiện tượng | Kiểm tiếp |
|---|---|
| Client có header nhưng log text thiếu ID | Kiểm tên key MDC và pattern `%X{requestId}`. Header và pattern là hai bước riêng |
| 200 có ID, 401 thiếu ID | Kiểm filter có chạy trước Security và bao quanh điểm xử lý 401 không |
| Advice ghi log 400/500 có ID, trang lỗi container thiếu ID | Kiểm thời điểm ghi. ERROR dispatch về sau có thể chạy sau cleanup hoặc trên thread khác |
| Log trong Service có ID, log từ executor thiếu ID | Kiểm vùng chuyển thread. MDC của thread gọi không tự có ở worker |
| Request sau đọc được ID cũ | Kiểm cleanup trong `finally` và cách khôi phục scope |

`OncePerRequestFilter` có quy tắc theo servlet dispatch. Mặc định filter mẫu bỏ qua ASYNC và ERROR dispatch, nên giới hạn bài là xử lý đồng bộ. Khi cần giữ ID cho dispatch sau, thiết kế nơi lưu ID theo request và gắn nó lại trong phạm vi dispatch phù hợp. Kiểm cả dispatcher types khi đăng ký. [OncePerRequestFilter API](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/filter/OncePerRequestFilter.html)

Với executor, ý tưởng là chụp context cần thiết lúc giao việc, lưu context cũ của worker, cài bản chụp quanh task và khôi phục trong `finally`. Việc kéo dài MDC trên thread nhận HTTP không đưa ID sang worker. Distributed tracing còn dùng trace/span và truyền context giữa dịch vụ. Request ID ở đây chỉ phục vụ đối chiếu.

## 5. Tự trace trước khi sang JSON logging

Giả sử A gửi ID `demo_A` rồi gặp lỗi. B không gửi ID và đi qua cùng thread sau đó. Hãy kể ID nào xuất hiện trong log của A, MDC sau khi A thoát chain có gì và ID nào được dùng khi B bắt đầu. Thử đổi A thành request bị Security từ chối 401 và chỉ ra chỗ đặt Filter để vẫn thấy ID.

## Tài liệu / video

- Đọc phần MDC theo thread và cleanup. [Logback MDC](https://logback.qos.ch/manual/mdc.html)
- Video tiếng Anh, đoạn từ 14:21 bàn về việc dọn MDC. [Distributed Logging with MDC](https://www.youtube.com/watch?v=ySXZ60R_2_M&t=861s)
- [Làm đề Lesson 02](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson2-lan2.md) · [Đáp án và rubric](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson2-lan2__DAPAN.md)
