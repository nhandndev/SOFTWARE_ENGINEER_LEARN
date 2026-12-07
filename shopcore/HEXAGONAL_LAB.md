# Mini project Product CRUD và Mock Payment

API quản lý Product gồm **id, name và price**. Ví dụ dùng số nguyên VND, chẳng hạn `250000` là 250.000đ. ID do PostgreSQL cấp.

Project là backend Spring Boot. Bạn đọc code trong IDE và có thể dùng [Postman collection](postman/Shopcore%20Hexagonal%20Lab.postman_collection.json) để gọi API.

## Đọc code từ Service xuống database

1. [ProductService](src/main/java/com/shopcore/productlab/application/ProductService.java) là chỗ bắt đầu. Nó nhận lệnh tạo, đọc, sửa, xóa qua [ProductRepositoryPort](src/main/java/com/shopcore/productlab/application/ProductRepositoryPort.java).
2. [Product](src/main/java/com/shopcore/productlab/domain/Product.java) là model Java của nghiệp vụ. Nó chuẩn hóa tên và kiểm giá dương.
3. [PostgresProductRepository](src/main/java/com/shopcorelab/product/persistence/PostgresProductRepository.java) triển khai port. Mở hai hàm **`toEntity` và `toDomain`** ở cuối file để xem mapping.
4. [ProductEntity](src/main/java/com/shopcorelab/product/persistence/ProductEntity.java) là model JPA của bảng `hexagonal_products`. [SpringDataProductRepository](src/main/java/com/shopcorelab/product/persistence/SpringDataProductRepository.java) thực hiện truy cập dữ liệu qua JPA.
5. [ProductLabConfiguration](src/main/java/com/shopcore/productlab/infrastructure/ProductLabConfiguration.java) là chỗ nối adapter PostgreSQL vào constructor của Service. [ProductController](src/main/java/com/shopcore/productlab/infrastructure/web/ProductController.java) nhận HTTP input và ánh xạ kết quả sang status.

```text
Lúc chạy:
ProductController → ProductService → ProductRepositoryPort
                                    → PostgresProductRepository → JPA → PostgreSQL

Lúc lưu: Product → toEntity → JPA save → toDomain → Product
Lúc đọc: PostgreSQL → JPA → ProductEntity → toDomain → Product
```

Hãy lần tay một lần tạo `Bàn phím` giá `250000`. Service tạo Product có ID rỗng. Adapter chuyển sang entity. PostgreSQL cấp ID lúc insert. Adapter chuyển entity đã lưu về domain Product để trả kết quả có ID. Khi sửa, Service tìm bản ghi trước rồi giữ lại ID cho lần lưu.

Trong source, adapter triển khai interface của application. Domain và Service chỉ dùng kiểu Java thuần. Package chứa persistence của lab nằm ngoài package scan mặc định, nên profile `hexagonal-lab` đăng ký rõ entity và Spring Data repository của bài này.

## Bảng API để đối chiếu khi đọc Controller

| Method và đường dẫn | Ý nghĩa | Kết quả thành công |
|---|---|---|
| `POST /api/products` | Tạo Product từ `{"name":"Bàn phím","price":250000}` | 201 |
| `GET /api/products` | Lấy danh sách | 200 |
| `GET /api/products/{id}` | Lấy một Product | 200 |
| `PUT /api/products/{id}` | Thay tên và giá | 200 |
| `DELETE /api/products/{id}` | Xóa một Product | 204 |

Tên rỗng hoặc giá không dương trả 400. Đọc, sửa hoặc xóa ID không tồn tại trả 404.

## Đọc luồng thanh toán giả lập

```text
OrderController → OrderService → ProductRepositoryPort → PostgreSQL
                              → PaymentPort → MoMo hoặc VNPay mock adapter
```

1. [OrderController](src/main/java/com/shopcore/orderlab/infrastructure/web/OrderController.java) nhận `POST /api/orders/checkout` với `productId` và `quantity`.
2. [OrderService](src/main/java/com/shopcore/orderlab/application/OrderService.java) lấy giá hiện tại từ Product đã lưu, nhân với số lượng rồi gọi `payment.pay(totalVnd)`. Product không tồn tại thì trả 404. Input sai hoặc tổng vượt giới hạn thì trả 400.
3. [PaymentPort](src/main/java/com/shopcore/orderlab/application/PaymentPort.java) là hợp đồng chung. [MoMoPaymentAdapter](src/main/java/com/shopcore/orderlab/infrastructure/payment/MoMoPaymentAdapter.java) và [VNPayPaymentAdapter](src/main/java/com/shopcore/orderlab/infrastructure/payment/VNPayPaymentAdapter.java) đều triển khai hợp đồng này và sinh mã giả lập với tiền tố riêng.
4. [OrderLabConfiguration](src/main/java/com/shopcore/orderlab/infrastructure/OrderLabConfiguration.java) chọn adapter khi app khởi động và inject vào Service.

Với Product có giá 250.000đ và số lượng 2, response trả `totalVnd: 500000` và `paymentReference` dạng `mock-momo-...` hoặc `mock-vnpay-...`. Đây là lượt checkout minh họa. Adapter sinh mã trong bộ nhớ, không gọi API thanh toán thật, không chuyển tiền. PostgreSQL chỉ lưu Product của lab.

## Chạy local nếu muốn quan sát

Từ thư mục `shopcore`, với JDK 21 và Docker đang chạy:

```bash
docker compose -f compose.hexagonal-lab.yml up -d --wait
./mvnw spring-boot:run -Dspring-boot.run.profiles=hexagonal-lab
```

API lắng nghe local ở `http://127.0.0.1:18081`. PostgreSQL của lab chạy trên cổng **15433** với volume riêng. Profile dùng Hibernate `ddl-auto=update` để tạo bảng trong database lab. Bạn có thể đọc hết code trong IDE trước khi chạy.

## Gọi bằng Postman

Import file `postman/Shopcore Hexagonal Lab.postman_collection.json`. Collection dùng `baseUrl = http://127.0.0.1:18081`. Gửi theo thứ tự **Create → List → Get → Update → Mock checkout → Delete**. Request Create lưu ID trả về vào biến `productId` khi nhận 201. Request Delete xóa đúng Product của lượt demo, nên để nó sau khi xem checkout.

Nếu gửi cả Update trước checkout, giá là 300.000đ và mua hai món cho tổng 600.000đ. Nếu bỏ qua Update, tổng là 500.000đ.

Adapter mặc định là MoMo. Để thấy cùng request chạy qua VNPay, dừng app rồi khởi động lại:

```bash
HEXAGONAL_LAB_PAYMENT_PROVIDER=vnpay ./mvnw spring-boot:run -Dspring-boot.run.profiles=hexagonal-lab
```

Gửi lại Mock checkout trước bước Delete, hoặc tạo Product mới nếu đã xóa. Quan sát tiền tố `paymentReference` đổi sang `mock-vnpay-` trong khi use case vẫn gọi cùng `PaymentPort`.
