# Chặng 4 · DevOps & Engineering — học theo tư duy

> Mục đích: hiểu phần mềm được đóng gói, kiểm tra, xuất bản và quan sát thế nào. Tài liệu 16 lesson chi tiết đã có theo từng module; file này là bản đồ để học theo đúng thứ tự và biết phần nào cần hiểu sâu, phần nào chỉ cần nhận diện.

## Chặng này trả lời bốn câu hỏi

1. **Docker:** Làm sao đưa app và môi trường chạy vào một gói có thể chạy nhất quán?
2. **GitHub Actions CI:** Làm sao tự động kiểm tra một thay đổi trước khi phát hành image?
3. **TDD & Coverage:** Làm sao biết test đang kiểm tra hành vi có ý nghĩa, và CI có chặn khi chất lượng dưới ngưỡng?
4. **Logging & Hexagonal:** Khi chạy thật có lỗi thì tìm dấu vết ở đâu; khi thay database/provider, phần nghiệp vụ phụ thuộc gì?

## Bản đồ M4

| Thứ tự | Module | 4 lesson | Cần hiểu sau module |
|---|---|---|---|
| 1 | [M4-1 · Docker & Compose](M4_1_Docker/README.md) | Image/container lifecycle → Dockerfile, multi-stage/cache → Compose, network/volume → healthcheck, secrets, debug | Phân biệt image với process đang chạy; vẽ được app–DB–Redis và chỉ ra network, port, volume, health, config nằm đâu. |
| 2 | [M4-2 · GitHub Actions CI](M4_2_GitHub_Actions_CI/README.md) | Event/workflow/runner → Maven tests/cache/reports → build & push GHCR → debug, badge, branch rules | Trace một lần PR từ event đến runner, test gate và artifact; biết trạng thái xanh đang chứng minh gì và chưa chứng minh gì. |
| 3 | [M4-3 · TDD & Coverage](M4_3_TDD_Coverage/README.md) | Red–Green–Refactor → unit/slice/integration và mock boundary → JaCoCo metric/gate → CI gate/test có ích | Giải thích test nào chứng minh rule nào; coverage đo code được chạy chứ không chứng minh nghiệp vụ đúng. |
| 4 | [M4-4 · Logging & Hexagonal](M4_4_Logging_Hexagonal/README.md) | Log level/an toàn → requestId/MDC → JSON log → domain/application/infrastructure, ports/adapters | Tìm một request qua log mà không lộ dữ liệu; chỉ ra phụ thuộc ngoài đi qua port/adapter thế nào. |

Thứ tự tạo thành một câu chuyện:

```text
Source code
   ↓ Docker build
Image ──→ Compose chạy app + dependency
   ↓ CI kiểm tra thay đổi
Test/coverage gate ──→ build và publish image
   ↓ ứng dụng chạy
Logs giúp trace; ports/adapters cô lập phần phụ thuộc ngoài
```

CI không tự làm cho test có ý nghĩa; Docker không tự sửa cấu hình app; image được push không có nghĩa đã deploy; JSON log không tự che secret; chia package không tự tạo Hexagonal Architecture.

## Cách học hợp với hướng hiện tại

Với mỗi lesson:

1. Nếu cần hình dung, xem **một video overview ngắn** trước. Dừng khi đã hiểu bức tranh; không cần xem playlist dài hoặc học thuộc lệnh.
2. Đọc lesson trong Notes làm tài liệu chính. Tự vẽ lại sơ đồ/luồng và dự đoán kết quả của các tình huống trong bài.
3. Làm đề lesson bằng lời hoặc pseudocode. Mỗi đề hiện có 8 câu × 5 điểm = 40; ngưỡng 34/40. Chấm theo nguyên nhân, hậu quả, trách nhiệm và bằng chứng; không đòi thuộc cú pháp.
4. Đối chiếu đáp án, ghi lại câu còn thiếu. Chỉ xem ví dụ/lệnh trong lesson như cách minh họa để tra khi cần.

### Riêng M4-1 Docker: học bằng thao tác và quan sát

Docker là module **thực hành nhiều**: nên dành phần lớn buổi học cho các thao tác nhỏ rồi quan sát `image`, `container`, logs, ports, network và volume thay đổi thế nào. Mỗi lesson nên có một lượt làm ngắn: build/run/stop ở lesson 1; đọc Dockerfile và build context ở lesson 2; khởi động hai container và kiểm tra DNS/volume ở lesson 3; cố ý tạo trạng thái lỗi rồi đọc health/log/config ở lesson 4.

Đây là các thử nghiệm nhỏ trong môi trường local, không phải project phải hoàn thành để được xác nhận hiểu lý thuyết. Chỉ dùng tên image/container/Compose project riêng cho bài học; trước lệnh xóa volume/container, kiểm đúng tên để tránh đụng dữ liệu khác. Không cần publish image, dùng dữ liệu production hoặc biến `shopcore` thành deliverable bắt buộc.

Bạn có thể chọn **không làm project/deliverable** trong lượt học theo hướng hiểu khái niệm. Khi đó trạng thái chỉ ghi đạt phần học; không ghi rằng Docker image, workflow, coverage gate hoặc logging đã chạy/merge vào `shopcore`.

## Video và tài liệu

Video dùng để nhìn thấy luồng, lesson dùng để học khái niệm và các giới hạn. Tìm video theo chủ đề dưới đây; chọn video mới vừa đủ, dùng Docker Compose V2 và giao diện GitHub Actions hiện hành. Không cần phụ thuộc một creator/video cố định.

| Module | Từ khóa tìm video | Tài liệu official để tra |
|---|---|---|
| Docker | `Docker image vs container Dockerfile Compose network volume healthcheck explained` | [Docker multi-stage builds](https://docs.docker.com/build/building/multi-stage/) · [Docker Compose](https://docs.docker.com/compose/) |
| CI | `GitHub Actions workflow runner jobs needs Maven pull request explained` | [GitHub Actions](https://docs.github.com/en/actions) · [Build and test Java with Maven](https://docs.github.com/en/actions/automating-builds-and-tests/building-and-testing-java-with-maven) |
| TDD/Coverage | `TDD red green refactor JaCoCo coverage gate Maven explained` | [Spring Boot testing](https://docs.spring.io/spring-boot/reference/testing/index.html) · [JaCoCo Maven](https://www.jacoco.org/jacoco/trunk/doc/maven.html) |
| Logging/Hexagonal | `MDC request id structured logging hexagonal architecture ports adapters` | [Spring Boot logging](https://docs.spring.io/spring-boot/reference/features/logging.html) · [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html) |

## Phần quan trọng không nên học lướt

- **M4-1:** `localhost` phụ thuộc process đang ở host hay container; host port khác container port; volume không thay backup; `running` không đồng nghĩa `ready`; secret không nên đóng gói vào image.
- **M4-2:** workflow chạy theo event và runner sạch; `needs`/condition quyết định job publish; cache chỉ tăng tốc, không thay bước test; publish image khác deploy; quyền/token cần tối thiểu.
- **M4-3:** test phải thất bại khi rule sai; mỗi test level có phạm vi chứng minh khác nhau; coverage là số đo, không phải chứng nhận correctness; gate phải fail thật khi thiếu dữ liệu hoặc dưới threshold.
- **M4-4:** log đủ để truy vết nhưng không ghi token/prompt/PII; MDC cần cleanup/propagation đúng vòng đời; log JSON phải giữ event/schema; ports/adapters cô lập thay đổi hạ tầng mà không làm nghiệp vụ phụ thuộc framework.

## Điều chỉ cần nhận diện hoặc tra lúc làm

Không cần nhớ toàn bộ Docker flags, action inputs, plugin XML, logger encoder options hay class names. Nhận diện được file/setting cần tìm và hiểu tác động là đủ; khi thực hành hãy tra tài liệu official theo phiên bản dự án.

## Trạng thái và phạm vi

Đây là bản đồ học, không tự mở module, chấm bài hoặc đổi tiến độ. M4-1 đến M4-4 hiện có lesson/đề/đáp án riêng; trạng thái từng module vẫn lấy từ `05_TIEN_DO.md`. Các deliverable trong roadmap vẫn là phần thực hành riêng, không được coi đã hoàn thành chỉ vì đọc lesson hoặc làm bài kiểm tra lý thuyết.
