# M4-4 · Logging & Hexagonal Skeleton

> Tài liệu chuẩn bị sẵn theo roadmap 14h. Không tự mở module, cho pass hoặc ghi nhận đã merge deliverable. Không sửa code/POM shopcore thay bạn.

**Cách học hiện tại:** hiểu cách request được truy vết an toàn và vì sao port tách nghiệp vụ khỏi adapter. Xem video overview nếu cần; học lesson và làm đề tư duy, không cần refactor project để chốt phần lý thuyết. Bản đồ cả chặng: [Học M4 theo tư duy](../HOC_M4_THEO_TU_DUY.md).

Bạn đã quen Controller → Service → Repository. Module này trả lời hai câu thực tế: **request lỗi thì tìm dấu vết ở đâu**, và **đổi cách lưu/gọi dịch vụ thì phần nghiệp vụ có phải viết lại không**.

| Lesson | Bài học | Đề | Bài giải, rubric |
|---|---|---|---|
| 01 | [SLF4J, Logback và log có ích](LESSON_01_LOG_LEVELS_SAFE_LOGGING.md) | [Đề 1](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson1-lan2.md) | [Giải 1](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson1-lan2__DAPAN.md) |
| 02 | [RequestId và vòng đời MDC](LESSON_02_REQUEST_ID_MDC_FILTER.md) | [Đề 2](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson2-lan2.md) | [Giải 2](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-12-06__lesson2-lan2__DAPAN.md) |
| 03 | [Structured JSON và kiểm chứng log](LESSON_03_STRUCTURED_JSON_LOGGING.md) | [Đề 3](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-10-07__lesson3-lan1.md) | [Giải 3](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-10-07__lesson3-lan1__DAPAN.md) |
| 04 | [Domain, application, infrastructure](LESSON_04_HEXAGONAL_PORTS_ADAPTERS.md) | [Đề 4](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-10-07__lesson4-lan1.md) | [Giải 4](../../../Exams/de-kiem-tra/M4-4-logging-hexagonal__2026-10-07__lesson4-lan1__DAPAN.md) |

## Cách học

Đang học Logging qua khóa web? Xem [bài học bù Hexagonal và các điểm Logging cần đối chiếu](README_HOC_BU_HEXAGONAL_VA_LOGGING.md).

**Bản học lại ngày 2026-12-01.** Mở Lesson 01 trước, đọc tình huống timeout rồi lần theo các bước trong bảng. Bốn lesson dùng chung ví dụ báo phí giao hàng. Phần code Java và YAML đi sau phần giải thích để bạn có thể đối chiếu khi cần.

### Theo một request từ đầu đến cuối

Ví dụ trong bài là `GET /api/shipping-quote?productId=10&quantity=2`. Giả sử mỗi sản phẩm giá 250.000đ và đơn từ 500.000đ được miễn phí. Có hai câu cần tự trả lời khi đọc bài. Nếu request lỗi, tìm đúng dòng log bằng cách nào? Nếu đổi nơi lưu giá, phần nào cần sửa?

```mermaid
flowchart LR
    A["HTTP request"] --> B["Filter gắn requestId vào MDC"]
    B --> C["Controller chuyển input cho use case"]
    C --> D["Use case gọi port đọc giá"]
    D --> E["Adapter đọc giá từ nguồn dữ liệu"]
    E -->|Giá 250.000đ| F["Use case tính subtotal và gọi domain tính phí"]
    F -->|Phí 0đ| G["Controller trả HTTP response"]
    B -.-> H["Log có thể dùng chung requestId"]
    G --> I["Filter dọn MDC khi rời phạm vi xử lý"]
```

1. **Lesson 01.** Khi nguồn dữ liệu gặp lỗi, chọn một nơi ghi lỗi có đủ ngữ cảnh để điều tra. SLF4J là API bạn gọi trong Java, còn Logback xử lý mức log và xuất log trong cấu hình Boot mặc định với starters. Lỗi nghiệp vụ dự kiến có thể được ghi ở mức thấp hơn lỗi hạ tầng bất ngờ. [Spring Boot Logging](https://docs.spring.io/spring-boot/reference/features/logging.html).
2. **Lesson 02.** Filter đặt `requestId` vào MDC trước khi cho request đi tiếp. Trong luồng đồng bộ, các logger trên cùng thread có thể đọc ID đó. Dọn MDC trong `finally` vì thread có thể phục vụ request khác. Khi công việc sang thread khác, cần cơ chế truyền context phù hợp nếu muốn giữ cùng ID.
3. **Lesson 03.** Khi log xuất dưới dạng JSON, công cụ đọc log có thể lọc theo field `requestId`, `level` hoặc `event` thay vì tìm từ trong một chuỗi dài. Ví dụ tìm mọi event của cùng request rồi nhìn event cuối trước lỗi. JSON này đi ra luồng log, còn Controller dùng response JSON để trả kết quả nghiệp vụ cho client.
4. **Lesson 04.** Controller là adapter nhận HTTP. Use case điều phối đọc giá rồi gọi domain tính phí. Port đọc giá diễn tả nhu cầu của application, chẳng hạn “tìm giá theo product ID”. Adapter triển khai port bằng dữ liệu in-memory hoặc JPA. Khi đổi nguồn giá, kiểm adapter và cấu hình inject trước. Rule miễn phí vẫn nằm trong domain nếu hợp đồng về giá giữ nguyên. [Hexagonal Architecture của Alistair Cockburn](https://alistair.cockburn.us/hexagonal-architecture).

Khi đọc sơ đồ Hexagonal, phân biệt hai hướng. **Lúc chạy**, use case gọi port và lời gọi tới implementation của adapter. **Trong source**, application khai báo và dùng port, còn infrastructure import port để triển khai. Đó là lý do logic tính phí có thể chạy với một nguồn giá giả định ngay cả khi chưa dựng PostgreSQL.

**Tự kiểm sau khi đọc.** Giả sử hai request chạy nối tiếp trên cùng thread và request đầu ném exception. Chỗ nào phải dọn ID? Nếu request tiếp theo có phí sai dù dữ liệu giá đúng, bạn đọc rule trong domain hay adapter JPA? Đề riêng của từng lesson nằm trong bảng trên.

Bốn buổi khoảng 3,5h: đọc một lesson, trace ví dụ, tự trả lời đề rồi mới mở bài giải. Mỗi đề **PHONG_VAN theo lesson**, 8 tình huống ×5đ=40đ; đạt kiến thức lesson từ34/40, quy đổi điểm = điểm thô/40×100. Tổng32 câu, không phải đề DAY_DU cuối module. Được trả lời bằng lời hoặc pseudocode, chấm bản chất chứ không bắt thuộc import.

Ví dụ bám **Java21, Maven, shopcore Spring Boot4.1.1** hiện tại; DTO class, tiền BigDecimal. Logging dùng starter mặc định và JSON có sẵn của Boot, không thêm encoder bên thứ ba chỉ vì tutorial cũ. Code trong bài là mẫu học, chưa được thêm vào shopcore.

## Phạm vi

- Học mức log, context request, JSON và ranh giới phụ thuộc. Không triển khai ELK, Grafana, OpenTelemetry hay C4 đầy đủ.
- Hexagonal là skeleton cho một feature nhỏ; không ép rewrite toàn bộ CRUD, tạo interface cho mọi class hoặc tách Maven multi-module.
- Liên hệ AI Engineer: theo dõi request gọi model/provider bằng metadata an toàn và thay provider qua port. Không log prompt, dữ liệu người dùng hay API key mặc định; requestId không đo được chất lượng model.
- M1-6 Testing đang hoãn không cản đọc bài; các phép kiểm nhỏ trong bài giúp hiểu cơ chế, không tự coi là đã hoàn tất module Testing.
- Đọc hiểu ≠ đạt đề ≠ đã code/merge deliverable gốc. Trạng thái và capstone vẫn giữ như quyết định học hiện tại.

[Kế hoạch phủ kiến thức](LESSON_PLAN.md) · [Quy tắc chấm](QUY_TAC_CHAM.md) · [Kiểm chất lượng](QUALITY_REVIEW.md).

## Kiểm lại tài liệu

```bash
node Notes/M4_DevOps_Engineering/M4_4_Logging_Hexagonal/verify-structure.mjs
JAVA_HOME=$(/usr/libexec/java_home -v 21) node Notes/M4_DevOps_Engineering/M4_4_Logging_Hexagonal/verify-examples.mjs
```

Harness chạy trong thư mục tạm, không sửa project học. Cần JDK21 và Maven dependencies trong cache; thiếu cache là lỗi setup, không phải bằng chứng nghiệp vụ sai. Phạm vi đã kiểm và phần chưa kiểm được ghi riêng trong QUALITY_REVIEW.
