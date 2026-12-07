# Đọc source Hexagonal theo luồng

Bài này đọc source của **hexagonal-mini-project**. Mở file Java cạnh bài, tìm dòng theo số được ghi trong từng mục. Các dòng trống và dấu ngoặc đóng chỉ phân cách hoặc kết thúc khối. Một biểu thức trải qua nhiều dòng được giải thích cùng nhau.

## 1. Bắt đầu từ một lượt chạy

Giả sử Postman tạo một bàn phím giá **250000 VND**. PostgreSQL cấp ID **42**. Postman lưu ID, sửa giá lên **300000 VND**, rồi checkout **2** cái. Kết quả checkout có tổng **600000 VND**. Cuối cùng Postman xóa Product 42. ID thực tế tùy database của bạn.

```mermaid
flowchart LR
    P[Postman] --> PC[ProductController]
    P --> OC[OrderController]
    PC --> PS[ProductService]
    OC --> OS[OrderService]
    PS --> RP[ProductRepositoryPort]
    OS --> RP
    RP --> RA[PostgresProductRepository]
    RA --> J[Spring Data JPA]
    J --> DB[(PostgreSQL)]
    OS --> PP[PaymentPort]
    PP --> A[MoMo hoặc VNPay mock]
```

Các mũi tên biểu diễn **lời gọi khi app chạy**. Hai mũi tên từ port sang adapter nghĩa là Java gọi implementation Spring đã truyền vào. Nếu nhìn theo **dependency trong source**, chiều ở chỗ này quay ngược lại. `PostgresProductRepository implements ProductRepositoryPort` và mỗi payment adapter `implements PaymentPort`. Service khai báo interface, còn adapter phải import interface để triển khai.

## 2. Luồng khởi động và nối dependency

### [HexagonalApplication.java](src/main/java/com/hexagonalmini/HexagonalApplication.java#L6)

| Dòng | Ý nghĩa |
|---|---|
| 1 | Package gốc `com.hexagonalmini`. Vị trí này giúp Boot tìm controller, configuration, JPA entity và repository bên dưới theo cơ chế scan mặc định. |
| 3–4 | Import API khởi động Boot và annotation đánh dấu class khởi động. |
| 6–7 | `@SpringBootApplication` bật cấu hình tự động và component scan theo package gốc. Class là entry point của app. |
| 9–10 | JVM gọi `main`. `SpringApplication.run` đọc cấu hình, khởi tạo application context và web server. `args` truyền tham số dòng lệnh cho Boot. |

### [application.properties](src/main/resources/application.properties#L1) và [compose.yml](compose.yml#L1)

| File và dòng | Ý nghĩa |
|---|---|
| Properties 1–2 | App nhận HTTP ở `127.0.0.1:18082`. Đây là port Postman gọi. |
| Properties 3–5 | JDBC kết nối PostgreSQL ở cổng host `15434`, database `hexagonal_mini`, user `hexagonal_lab`. Password lấy từ biến môi trường, với giá trị mặc định phục vụ lab local. |
| Properties 6–7 | Comment đang dùng chữ “profile” từ bản cũ. File thực tế là cấu hình mặc định của project độc lập. `ddl-auto=update` để Hibernate tạo hoặc cập nhật bảng cho lab. |
| Properties 8 | Tắt Open EntityManager in View. Khi làm response, app dùng domain `Product`, đã có đủ dữ liệu sau mapping. |
| Properties 9 | Đọc `HEXAGONAL_LAB_PAYMENT_PROVIDER`, mặc định `momo`. Bean thanh toán lấy kết quả ở bước tạo context. |
| Compose 1, 3–5 | Tên project Compose và service PostgreSQL dùng image `postgres:17`. |
| Compose 6–9 | Giá trị khởi tạo database, user và password cho PostgreSQL. Password phải khớp app. Image dùng các giá trị này khi khởi tạo data directory mới. |
| Compose 10–13, 20–21 | Host mở `127.0.0.1:15434` và chuyển tới port `5432` trong container. Named volume giữ file dữ liệu qua lần stop/start. |
| Compose 14–18 | Docker chạy `pg_isready` mỗi 3 giây, chờ tối đa 3 giây cho một lần thử và đánh dấu unhealthy sau 20 lần thất bại liên tiếp. `up -d --wait` đợi service báo healthy. |

### [ProductLabConfiguration.java](src/main/java/com/hexagonalmini/product/infrastructure/ProductLabConfiguration.java#L10)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–8 | Package hạ tầng và các import của port, Service, hai lớp repository và annotation Spring. |
| 10–11 | Spring đọc class này để đăng ký bean. `proxyBeanMethods=false` phù hợp vì hai method nhận dependency qua tham số. Chúng không cần gọi trực tiếp method `@Bean` khác. |
| 12–15 | Spring Data tạo implementation cho `SpringDataProductRepository`. Spring truyền object đó vào tham số `jpa`, rồi method tạo `PostgresProductRepository`. Kiểu bean khai báo là `ProductRepositoryPort`. |
| 17–20 | Spring tìm bean có kiểu `ProductRepositoryPort`, truyền adapter vào tham số `repository`, rồi tạo `ProductService`. Controller nhận Service qua constructor ở bước Spring khởi tạo Controller. |

### [OrderLabConfiguration.java](src/main/java/com/hexagonalmini/order/infrastructure/OrderLabConfiguration.java#L12)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–10 | Package hạ tầng. File import cả adapter cụ thể, port và Service vì đây là chỗ ráp chúng với nhau. `@Value` đọc cấu hình. |
| 12–15 | Spring đọc configuration và gọi `labPayment`. Tham số `provider` lấy từ property `hexagonal.payment-provider`. Bean được khai báo kiểu `PaymentPort`. |
| 16–21 | `return switch` trả adapter tương ứng với `momo` hoặc `vnpay`. Giá trị khác ném lỗi khi tạo bean, làm startup thất bại. |
| 24–27 | Spring truyền cùng port Product đã có và port Payment vừa chọn, rồi `new OrderService(products, payment)`. Việc chọn adapter diễn ra khi app khởi động. |

## 3. Luồng tạo Product

### [ProductController.java](src/main/java/com/hexagonalmini/product/infrastructure/web/ProductController.java#L21)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–19 | Package web và các import. `ProductService` để gọi nghiệp vụ. `Product` là kiểu kết quả. `URI`, `ResponseEntity` và các annotation giúp xử lý HTTP. Ba kiểu từ `common` phục vụ phản hồi lỗi. |
| 21–24 | `@RestController` để Spring MVC đăng ký handler và ghi kết quả ra HTTP body. `@RequestMapping` đặt đường dẫn gốc. Field `final` giữ Service được inject. |
| 26–28 | Constructor nhận ProductService do Spring tạo trước đó. `this.service` là field, `service` bên phải là tham số. |
| 30–31 | `@PostMapping` ghép với đường dẫn gốc thành `POST /api/products`. `@RequestBody` yêu cầu Spring đọc JSON thành DTO trước khi vào method. |
| 32 | Trích tên và giá từ DTO, gọi Service. Khi dòng này hoàn tất ở nhánh thành công, repository đã trả Product có ID. |
| 33 | `URI.create` ghép đường dẫn của Product mới. `created(...)` đặt HTTP 201 và header `Location`. `.body(product)` đưa domain Product vào body để Jackson serialize. |
| 36–39 | GET đường dẫn gốc trả danh sách. MVC ghi list thành mảng JSON với HTTP 200. |
| 41–45 | GET theo ID. `@PathVariable("id")` lấy phần đường dẫn và Spring chuyển thành `long`. `orElseThrow` chỉ chạy khi Service trả rỗng. |
| 47–51 | PUT theo ID lấy hai nguồn độc lập. ID đến từ path, tên và giá từ JSON body. Nhánh thành công trả Product đã sửa. ID vắng mặt thành 404 qua `AppException`. |
| 53–59 | DELETE theo ID. `!service.delete(id)` đúng khi adapter trả về false. Nhánh đó ném lỗi. Nhánh còn lại tạo 204 với `ResponseEntity<Void>` và body rỗng. |
| 61–67 | Handler cục bộ bắt `Product.InvalidProduct`. Builder lấy code 400 và message trong exception. `badRequest()` đặt HTTP 400. |

### [ProductRequest.java](src/main/java/com/hexagonalmini/product/infrastructure/web/ProductRequest.java#L3)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–5 | Class DTO ở package web. `name` là chuỗi. `price` dùng `Long` để biểu diễn thiếu giá bằng `null`. Class có constructor không tham số mặc định của Java. |
| 7–9, 15–17 | Getter trả field tương ứng để Controller lấy ra. |
| 11–13, 19–21 | Setter để Jackson gán giá trị đọc được từ JSON. Ví dụ `"price":250000` đi vào `setPrice(250000L)`. |

### [ProductService.java](src/main/java/com/hexagonalmini/product/application/ProductService.java#L14)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–5 | Package application. Import model nghiệp vụ và kiểu Java chuẩn để biểu diễn danh sách hoặc kết quả có thể vắng. |
| 7–12 | Service giữ port kiểu interface, nhận từ constructor. Object nằm trong field lúc chạy là adapter PostgreSQL đã tạo ở phần cấu hình. |
| 14–16 | Tạo `Product` với ID null vì đây là bản ghi mới. Java chạy constructor Product trước khi gọi `save`. Nếu tên hoặc giá sai, exception phát sinh trước khi gọi repository. |
| 18–24 | Đọc một và đọc danh sách ủy quyền cho port. Service giữ `Optional` cho trường hợp chưa tìm thấy để Controller chọn phản hồi HTTP. |
| 26–29 | Tìm dữ liệu cũ. Nếu có, hàm trong `map` tạo Product mới với **ID cũ** và nội dung request rồi lưu. Nếu không thấy, hàm trong `map` được bỏ qua và kết quả vẫn rỗng. |
| 31–33 | Chuyển yêu cầu xóa cho port và trả lại kết quả boolean. |

### [Product.java](src/main/java/com/hexagonalmini/product/domain/Product.java#L3)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–6 | Model domain Java thuần. Class `final` và ba field `final` giúp trạng thái được gán lúc xây dựng. `Long id` cho phép null trước khi insert. Giá dùng `long` và biểu diễn VND nguyên. |
| 8–11 | Constructor kiểm tra tên. Điều kiện `||` dừng ở vế đúng đầu tiên, vì thế `name == null` bảo vệ các lời gọi sau. `isBlank()` loại chuỗi toàn khoảng trắng, `strip().length()` đo tên sau khi bỏ khoảng trắng hai đầu. |
| 12–14 | Kiểm `null` trước khi so sánh `price <= 0`, vì phép so sánh cần Java unbox `Long` thành số nguyên thủy. |
| 15–18 | Giữ ID, lưu tên đã chuẩn hóa và lưu giá đã hợp lệ. |
| 20–30 | Ba getter trả từng thuộc tính. Adapter dùng chúng để map sang entity. Jackson dùng chúng để viết JSON response từ Product. |
| 32–36 | `InvalidProduct` là exception riêng nằm trong Product. `static` cho phép dùng kiểu lỗi mà không cần một Product instance. `super(message)` chuyển lỗi lên constructor của lớp cha. |

### [ProductRepositoryPort.java](src/main/java/com/hexagonalmini/product/application/ProductRepositoryPort.java#L7)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–7 | Interface do application sở hữu. Kiểu tham số và kết quả dùng domain Product và các kiểu Java chuẩn. |
| 8 | `save` nhận Product và trả Product sau khi lưu, có thể chứa ID vừa được database cấp. |
| 9 | `findById` dùng Optional để thể hiện có hoặc thiếu một Product. |
| 10 | `findAll` trả danh sách domain Product. |
| 11 | `deleteById` trả true nếu đã xóa được một Product, false khi ID vắng mặt. |

### [PostgresProductRepository.java](src/main/java/com/hexagonalmini/product/infrastructure/persistence/PostgresProductRepository.java#L9)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–7 | Package persistence. Import port để triển khai, Product để map, List và Optional cho kết quả, Sort để sắp xếp theo ID. |
| 9–14 | `implements` đặt trách nhiệm thực hiện mọi method của port lên adapter. Constructor nhận JPA repository và giữ trong field `jpa`. |
| 16–20 | `@Override` xác nhận method thực hiện hợp đồng của port. `toEntity(product)` map đầu vào, `jpa.save(entity)` lưu, `toDomain(...)` map **object trả về từ save**. Ý nghĩa quan trọng khi JPA có thể trả instance khác trong nhánh merge. |
| 22–25 | JPA trả `Optional<ProductEntity>`. `map(this::toDomain)` gọi hàm mapper khi có entity, biến kết quả thành `Optional<Product>`. |
| 27–30 | Yêu cầu JPA sắp theo `id` tăng dần rồi map từng entity trong danh sách sang domain. |
| 32–35 | JPA trả số dòng đã xóa, adapter chuyển thành boolean qua `> 0`. |
| 37–39 | Mapping khi ghi. Lấy ID, tên, giá từ Product và gọi constructor ProductEntity. |
| 41–43 | Mapping khi đọc hoặc sau khi ghi. Tạo Product từ các giá trị đã lưu. Constructor Product kiểm tra lại quy tắc domain. |

### [ProductEntity.java](src/main/java/com/hexagonalmini/product/infrastructure/persistence/ProductEntity.java#L10)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–8 | Package persistence và import annotation Jakarta Persistence. |
| 10–15 | `@Entity` đăng ký class với JPA. `@Table` chọn bảng. `@Id` đánh dấu khóa chính, `IDENTITY` lấy ID do DB sinh khi insert. Annotation đặt trên field nên JPA dùng field access. |
| 17–21 | Mapping cột `name` không null, dài tối đa 100 khi Hibernate tạo schema tương ứng. `price` là số nguyên `long`. Ràng buộc giá lớn hơn 0 được kiểm trong domain của lab. |
| 23–24 | Constructor không tham số có quyền protected để JPA khởi tạo entity lúc đọc dữ liệu. |
| 26–30 | Constructor dành cho mapper. Cùng package nên adapter gọi được constructor package-private. |
| 32–42 | Getter package-private cung cấp dữ liệu cho `toDomain`. |

### [SpringDataProductRepository.java](src/main/java/com/hexagonalmini/product/infrastructure/persistence/SpringDataProductRepository.java#L9)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–7 | Package persistence. Import interface JPA và annotation khai báo truy vấn ghi. |
| 9 | Từ `JpaRepository<ProductEntity, Long>`, Spring Data tạo implementation có sẵn `save`, `findById`, `findAll`. |
| 10–11 | `@Modifying` báo cho Spring Data đây là truy vấn thay đổi dữ liệu. `@Transactional` thực hiện DELETE trong transaction. |
| 12–13 | JPQL dùng tên entity và thuộc tính `p.id`. `@Param` buộc đối số Java vào `:id`. `int` trả số dòng bị ảnh hưởng. |

**Lần lại giá trị sau POST.** Với `{"name":"  Bàn phím  ","price":250000}`, DTO giữ chuỗi nguyên, domain bỏ khoảng trắng thành `Bàn phím`, adapter gửi entity có ID null đi lưu, PostgreSQL tạo ID, adapter trả domain có ID, Controller trả 201. Header `Location` và body lấy **cùng ID vừa lưu**.

## 4. Luồng checkout

### [OrderController.java](src/main/java/com/hexagonalmini/order/infrastructure/web/OrderController.java#L23)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–12 | Package web và import lỗi dùng chung, OrderService, kiểu HTTP và MVC annotations. |
| 14–21 | Đăng ký REST Controller ở gốc `/api/orders`. Constructor injection lưu Service vào field `orders`. |
| 23–26 | Nhận POST ở `/checkout`. Tách ID và số lượng đã bind từ request rồi gọi Service. Nếu Product không có, `orElseThrow` tạo AppException để advice trả 404. Nếu thành công, Spring viết CheckoutResult thành JSON với 200. |
| 29–35 | Handler cục bộ nhận `InvalidOrder`, đặt HTTP 400 và dựng JSON lỗi từ message của exception. |
| 37–38 | Record request có hai field kiểu boxed, nên field thiếu có thể được biểu diễn bằng null. Java sinh accessor `productId()` và `quantity()`. |

### [OrderService.java](src/main/java/com/hexagonalmini/order/application/OrderService.java#L16)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–9 | Application import port Product, domain Product và Optional. Field `products` dùng để hỏi giá lưu trong DB. Field `payment` dùng để gửi số tiền. |
| 11–14 | Constructor nhận hai port đã được Spring nối với adapter cụ thể. |
| 16–19 | Kiểm ID và quantity phải có, phải dương. Biểu thức `||` kiểm null trước mỗi phép so sánh số. |
| 21–23 | Tìm Product qua port. Nếu có thì lambda gọi `payFor`. Nếu thiếu thì trả Optional rỗng ngay, thanh toán chưa được gọi. |
| 25–31 | Hàm riêng nhận Product đã tìm được và quantity hợp lệ. `Math.multiplyExact` tính giá nhân số lượng và ném `ArithmeticException` nếu tràn `long`. Catch đổi lỗi đó thành `InvalidOrder` để web trả 400. |
| 33–35 | Gửi tổng tiền vào adapter qua `payment.pay(totalVnd)`. Ghép ID, số lượng, tổng tiền và mã trả về thành kết quả checkout. |
| 37–38 | Record CheckoutResult là kết quả của use case. Java sinh constructor và accessor cho bốn thành phần. |
| 40–44 | Kiểu lỗi riêng để Controller nhận diện lỗi input checkout và lỗi tràn tổng. Constructor chuyển message lên lớp cha. |

### [PaymentPort.java](src/main/java/com/hexagonalmini/order/application/PaymentPort.java#L3)

- Dòng 1–3 đặt hợp đồng trong package application.
- Dòng 4 định nghĩa đầu vào là tổng tiền VND và đầu ra là mã tham chiếu. Signature chỉ dùng kiểu Java, đủ để OrderService gọi qua bất kỳ implementation nào phù hợp.

### [MoMoPaymentAdapter.java](src/main/java/com/hexagonalmini/order/infrastructure/payment/MoMoPaymentAdapter.java#L6) và [VNPayPaymentAdapter.java](src/main/java/com/hexagonalmini/order/infrastructure/payment/VNPayPaymentAdapter.java#L6)

| Dòng trong mỗi file | Ý nghĩa |
|---|---|
| 1, 3–4 | Nằm trong package hạ tầng payment. Import interface do application định nghĩa và UUID từ Java. |
| 6–8 | Class triển khai port. `@Override` giúp compiler kiểm tra chữ ký `pay(long amountVnd)`. |
| 9 | Ghép tiền tố `mock-momo-` hoặc `mock-vnpay-` với UUID mới. `amountVnd` hiện chưa được xử lý trong adapter. Số tiền được tính ở Service và trả trong CheckoutResult. |

Sau PUT, giá ID 42 là 300000. Gửi checkout với `{"productId":42,"quantity":2}`, Service đọc giá đó và tính **600000**, rồi gọi adapter mà Spring chọn. App mới với biến môi trường `HEXAGONAL_LAB_PAYMENT_PROVIDER=vnpay` sẽ trả mã `mock-vnpay-…` cho cùng request. Hai adapter chỉ mô phỏng thành công. Checkout hiện không ghi Order hoặc Payment xuống database. Gọi POST hai lần sẽ tạo hai mã demo khác nhau.

## 5. Luồng lỗi từ chỗ phát hiện tới HTTP response

| Tình huống | Nơi phát hiện | Nơi tạo response |
|---|---|---|
| `GET /api/products/abc` | Spring MVC chuyển path param sang long thất bại, trước khi vào method Controller. | Advice bắt `MethodArgumentTypeMismatchException` và trả 400. |
| JSON sai cú pháp | Bộ đọc JSON của MVC thất bại trước khi vào method Controller. | Advice bắt `HttpMessageNotReadableException` và trả 400. |
| Product có giá 0 | Constructor Product ném `InvalidProduct` khi Service gọi `new Product`. | Handler cục bộ của ProductController trả 400. |
| Checkout quantity 0 | OrderService ném `InvalidOrder` trước bước đọc Product. | Handler cục bộ của OrderController trả 400. |
| Product không tồn tại | Repository trả rỗng hoặc trả false khi xóa. Controller chuyển tình huống này thành `AppException`. | Advice trả 404. |
| Exception không khớp handler cụ thể trong các luồng trên | Lỗi đi ra khỏi handler MVC. | Handler dự phòng log lỗi và trả 500 kèm code 9999. |

### [ErrorCode.java](src/main/java/com/hexagonalmini/common/ErrorCode.java#L6)

- Dòng 1, 3–7 khai báo package chung, import Lombok và kiểu HTTP status. `@Getter` sinh getter cho các field của enum.
- Dòng 8 khai báo lỗi dự phòng. `9999` nằm trong JSON body, HTTP status là 500.
- Dòng 10–21 quy định mã, message và status 400 cho param sai kiểu và request body không đọc được.
- Dòng 23–27 mô tả Product không tồn tại. Cả mã trong body lẫn HTTP status đều là 404.
- Dòng 29–38 lưu ba giá trị trên mỗi hằng enum. Constructor nhận chúng theo thứ tự code, message, status.

### [AppException.java](src/main/java/com/hexagonalmini/common/AppException.java#L9) và [ApiErrorResponse.java](src/main/java/com/hexagonalmini/common/ApiErrorResponse.java#L7)

- **AppException dòng 1, 3–10** khai báo package, bật getter của Lombok và đặt field private. Class extends RuntimeException, chứa `ErrorCode` cố định sau khi tạo.
- **AppException dòng 11–14** gọi `super(errorCode.getMessage())` để exception có message, rồi giữ enum cho advice đọc code và status.
- **ApiErrorResponse dòng 1, 3–6** khai báo package và import Jackson, Lombok.
- **ApiErrorResponse dòng 7–13** sinh getter, setter, builder và hai constructor. `@FieldDefaults` đặt field private. `NON_NULL` bỏ thuộc tính null khi Jackson viết JSON. Field `int code` luôn có giá trị vì là kiểu nguyên thủy.
- **ApiErrorResponse dòng 14–17** khai báo đúng hai trường JSON là `code` và `message`.

### [GlobalExceptionHandler.java](src/main/java/com/hexagonalmini/common/GlobalExceptionHandler.java#L12)

| Dòng | Ý nghĩa |
|---|---|
| 1, 3–10 | Khai báo package chung. Import logger, kiểu HTTP, MVC advice và các loại exception cần nhận diện. |
| 12–14 | Lombok sinh field logger `log`. `@RestControllerAdvice` đăng ký nơi Spring MVC có thể dùng để xử lý lỗi chung của Controller. |
| 15–23 | Bắt AppException, lấy enum từ exception, lấy code/message để dựng body, rồi lấy HTTP status riêng để dựng response. |
| 25–38 | Nhánh dành cho Bean Validation, đọc field error đầu tiên và dùng message dự phòng nếu cần. Hai controller hiện kiểm input nghiệp vụ bằng constructor hoặc Service, nên request ví dụ không đi qua nhánh này. |
| 39–48 | Nhánh fallback bắt Exception. Log exception cùng stack trace ở server. Response dùng thông báo chung của ErrorCode. |
| 49–57 | Bắt lỗi chuyển kiểu đối số, chọn `INVALID_PARAMETER`, dựng body và trả 400. |
| 58–66 | Bắt lỗi không đọc được request body, chọn `INVALID_REQUEST_BODY`, dựng body và trả 400. |

## 6. File build và Postman

### [pom.xml](pom.xml#L7)

- **Dòng 1–5** khai báo XML và định dạng POM Maven.
- **Dòng 7–12** đặt Spring Boot parent theo version trong source. `relativePath` rỗng để Maven lấy parent từ kho artifact.
- **Dòng 14–18** đặt group, artifact, version, tên và mô tả. Tên JAR mặc định lấy từ artifact và version.
- **Dòng 20–23** đặt Java 21 và compiler release 21.
- **Dòng 25–48** thêm JPA cho persistence, JDBC driver PostgreSQL lúc chạy, Web MVC cho HTTP và Lombok cho code sinh lúc compile. `optional` hạn chế truyền Lombok sang project phụ thuộc.
- **Dòng 50–63** dùng Boot plugin để đóng gói JAR chạy được và loại Lombok khỏi phần đóng gói.
- **Dòng 64–78** đăng ký Lombok trong annotation processor của Maven Compiler Plugin rồi đóng các khối cấu hình.
- [Wrapper properties](.mvn/wrapper/maven-wrapper.properties) đặt version wrapper, kiểu wrapper script và URL bản Maven. [mvnw](mvnw) là script chạy trên macOS/Linux, [mvnw.cmd](mvnw.cmd) là bản Windows. Hai file wrapper là script build tiêu chuẩn.

### [Postman collection](postman/Hexagonal%20Mini%20Project.postman_collection.json)

| Dòng | Ý nghĩa |
|---|---|
| 1–16 | Tên, metadata, chuẩn collection, biến `baseUrl` và `productId`. Description còn nhắc profile cũ. Project hiện chỉ cần chạy theo [README](README.md). |
| 17–48 | Request Create có method POST, header JSON và body tên/giá. `{{baseUrl}}` lấy giá trị từ collection. |
| 49–64 | Script chạy sau Create. Nếu nhận 201, đọc `id` từ JSON và lưu vào biến collection dạng chuỗi. Nếu không, xóa biến để các request sau khỏi dùng ID cũ. |
| 65–101 | List gọi URL gốc. Get ghép `{{productId}}` vào path. |
| 102–134 | Update dùng PUT vào ID đã lưu, body chứa tên mới và giá 300000. |
| 135–167 | Checkout gửi productId vào JSON dưới dạng số sau khi nội suy và quantity 2. Body chỉ hợp lệ khi đã có ID từ bước Create. |
| 168–201 | Delete ghép ID vào path. Script chỉ xóa biến collection nếu server trả 204. |

Để nhìn rõ hai biên của Hexagonal trong IDE, đặt breakpoint ở [`PostgresProductRepository.save()`](src/main/java/com/hexagonalmini/product/infrastructure/persistence/PostgresProductRepository.java#L17) và [`payment.pay(totalVnd)`](src/main/java/com/hexagonalmini/order/application/OrderService.java#L33). Ở breakpoint đầu, quan sát cùng ba giá trị đổi kiểu từ Product sang ProductEntity rồi trở lại Product đã có ID. Ở breakpoint sau, xem debugger báo implementation thực tế của `payment` là MoMo hay VNPay.
