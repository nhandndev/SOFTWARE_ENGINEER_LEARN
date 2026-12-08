# M5-1 · Redis & Caching

## Lý thuyết ngắn

Đọc bốn bài theo thứ tự. Mỗi bài dùng cùng ví dụ danh sách Product và có một câu tự kiểm kèm giải thích ngắn.

| Lesson | File | Nắm được gì |
|---|---|---|
| 01 | [Redis, key và TTL](LY_THUYET_01_REDIS_KEY_TTL.md) | Dữ liệu gốc, String/Hash và khi nào bản cache hết hạn |
| 02 | [Cache-aside qua Spring Boot](LY_THUYET_02_CACHE_ASIDE_SPRING.md) | Hit/miss, proxy và key theo kết quả |
| 03 | [Invalidation khi đổi giá](LY_THUYET_03_INVALIDATION.md) | Xóa đúng key sau khi DB commit |
| 04 | [Đo hiệu quả và xử lý lỗi](LY_THUYET_04_DO_VA_XU_LY_LOI.md) | Đọc p95, hit rate, query count và hiểu timeout |

## Thực hành và kiểm tra

| Bước | Mở file | Kết quả cần thấy |
|---|---|---|
| 1 · Code Spring Boot dùng chung | [Spring Boot cache danh sách Product](THUC_HANH_SPRING_BOOT.md) | Hiểu key, String/Hash, TTL, proxy và luồng GET → GET → PUT → GET |
| 2 · Lab A | [Spring Boot local + Redis Cloud](LAB_A_REDIS_CLOUD.md) | Kết nối từ máy bạn. Thấy cache hit, TTL và cache bị xóa khi đổi giá |
| 3 · Lab B | [Spring Boot trên EC2 + AWS ElastiCache](LAB_B_AWS_ELASTICACHE.md) | Kết nối qua VPC, Security Group, TLS và AUTH. Lặp lại đúng kịch bản Lab A |
| 4 · Tự kiểm | [Đề tư duy rộng](../../../Exams/de-kiem-tra/M5-1-redis__2026-12-07__thuc-hanh-lan1.md) · [Bài giải và rubric](../../../Exams/de-kiem-tra/M5-1-redis__2026-12-07__thuc-hanh-lan1__DAPAN.md) | 8 câu × 5đ, đạt từ 34/40 |

Hai lab dùng nguồn Product giả trong RAM để bạn quan sát số lần đọc nguồn trước khi nối PostgreSQL. Code mẫu nằm trong bài Spring Boot và có lệnh trích ra thư mục tạm.

## Bốn lesson tra cứu sâu

| Lesson | Bài học | Đề | Bài giải / rubric |
|---|---|---|---|
| 01 | [Redis, string/hash, key và TTL](LESSON_01_REDIS_KEYS_TYPES_TTL.md) | [Đề 1](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson1-lan1.md) | [Giải 1](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson1-lan1__DAPAN.md) |
| 02 | [Cache-aside, Spring Cache và product list](LESSON_02_CACHE_ASIDE_SPRING_CACHE.md) | [Đề 2](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson2-lan1.md) | [Giải 2](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson2-lan1__DAPAN.md) |
| 03 | [Invalidation, commit và dữ liệu cũ](LESSON_03_INVALIDATION_CONSISTENCY.md) | [Đề 3](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson3-lan1.md) | [Giải 3](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson3-lan1__DAPAN.md) |
| 04 | [Đo latency, cache lỗi và giới hạn](LESSON_04_MEASUREMENT_FAILURES.md) | [Đề 4](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson4-lan1.md) | [Giải 4](../../../Exams/de-kiem-tra/M5-1-redis__2026-10-07__lesson4-lan1__DAPAN.md) |

## Đề luyện theo từng lesson

Nếu muốn ôn riêng một mảng, dùng đề tương ứng trong bảng trên. Mỗi đề **PHONG_VAN theo lesson**, 8tình huống×5đ=40đ, đạt từ34/40. Điểm quy đổi=điểm thô/40×100. Tổng32câu, không phải đề DAY_DU cuối module. Được dùng lời/pseudocode; gắt về logic/key/consistency, không ép thuộc import.

## Bối cảnh thống nhất

- Java21, Maven, shopcore Boot4.1.1 hiện có; dependency theo BOM, không tự pin Spring Data/Jackson từ tutorial cũ.
- Redis lab chọn7.4Alpine để cố định phạm vi lệnh, không tuyên bố đây là phiên bản mới nhất. Cache không persistence ở lab vì DB vẫn là nguồn gốc dữ liệu.
- Feature: public catalog list Product với category/keyword/page/size/sort, DTO class và BigDecimal. Không cache dữ liệu riêng từng user bằng key dùng chung.
- Giá trị cache là DTO page đã materialize, không JPA entity/LAZY proxy hoặc PageImpl. Key có đầy đủ tham số đã chuẩn hóa; cùng chuẩn hóa phải áp dụng cho query thật.
- TTL60giây là **giả định học**, không lời khuyên mọi dự án. Sau update/create/delete thì invalidate các list liên quan; không chỉ xóa key productId rồi nghĩ list đã đúng.
- Skeleton repository trong bài là contract và fake để kiểm cache. JPA/Controller/error mapping đầy đủ tiếp tục theo style shopcore; mẫu không phải project thay thế đã hoàn tất.
- Liên hệ AI Engineer: cache metadata hoặc kết quả deterministic có version/quyền rõ; không mặc định cache prompt/PII/output model giữa người dùng. Không học vector DB, semantic cache hoặc distributed lock implementation trong module này.

## Học xong nghĩa là gì?

Đọc xong: hiểu cơ chế. Đạt đề: đạt kiến thức lesson. Deliverable gốc: tích hợp cache-aside product list, TTL/invalidation và đo trước–sau trên shopcore thật. Đang hoãn capstone thì ghi nhận đúng như vậy, không tự cho merge/pass.

[Kế hoạch phủ kiến thức](LESSON_PLAN.md) · [Quy tắc chấm](QUY_TAC_CHAM.md) · [Báo cáo kiểm chất lượng](QUALITY_REVIEW.md).

## Kiểm lại ví dụ

```bash
node Notes/M5_Scalability/M5_1_Redis/verify-structure.mjs
```

Harness Java dùng Redis lab riêng, JDK21 và Maven cache. Không trỏ vào Redis có dữ liệu thật. Hướng dẫn và kết quả cụ thể trong QUALITY_REVIEW; kiểm chức năng không đồng nghĩa benchmark production.
