# Đáp án và rubric · M3-5 Lesson 01 · Tư duy rộng lần 3

> Chấm [đề lần 3](M3-5-openapi-client__2026-11-25__lesson1-lan3.md), theo ý nghĩa câu trả lời. Không dùng các yêu cầu sâu của đề lần 2 để trừ điểm bản này.

**Tổng 40 điểm, đạt kiến thức từ 34/40.** Chuẩn hóa điểm thô / 40 × 100. Đề chưa làm đủ chỉ có điểm tạm. Không cộng điểm từ các bản đề khác để tạo điểm giả.

Chấp nhận lời tự nhiên, giải thích ngắn nhưng đúng, hoặc sơ đồ. Không yêu cầu code, tên exception, thuật ngữ SSRF/idempotency, Mono/operator/scheduler, timeout level/buffer, BigDecimal hoặc cấu hình springdoc. Phần hiểu sai dữ liệu/quyền/remote side effect vẫn chấm nghiêm đúng vế được hỏi.

## Câu 1 — Luồng và vai trò (5 điểm)

**Trả lời đủ:** Frontend → Controller → Service → CarrierClient/adapter gọi HTTP → hãng; hãng trả kết quả → backend kiểm/mapping → Controller trả frontend. Controller nhận/trả HTTP local, Service điều phối/nghiệp vụ, client nói chuyện với hệ thống ngoài. Có hai cuộc gọi HTTP: frontend gọi shopcore (shopcore là server), shopcore gọi hãng (shopcore là client). Chưa có nhu cầu DB nên không bắt thêm Repository; khi cần lưu/đọc dữ liệu local mới thêm phần đó.

| Ý được hỏi | Điểm |
|---|---|
| Luồng đi/về hợp lý, phân biệt trách nhiệm Controller/Service/HTTP client | 2 |
| Hai cuộc gọi HTTP và hai vai trò của shopcore | 2 |
| Không bắt thêm Repository/DB vì dữ kiện chưa cần lưu/đọc local | 1 |

Không bắt thuộc tên CarrierClient; dùng “lớp tích hợp/API adapter” được. Đặt tên lớp khác không tự là lỗi nếu hiểu đúng trách nhiệm.

## Câu 2 — Công cụ gọi API và tài liệu hợp đồng (5 điểm)

**Trả lời đủ:** WebClient thực hiện HTTP outbound. OpenAPI mô tả cách dùng/hợp đồng API để người và công cụ hiểu; riêng việc viết tài liệu không tự hiện thực lời gọi hãng. WebClient có thể dùng trong app MVC; không phải đổi toàn server sang reactive mới gọi được hãng.

| Ý được hỏi | Điểm |
|---|---|
| Hiểu WebClient là công cụ gửi request/nhận response ra ngoài | 2 |
| Hiểu OpenAPI là mô tả hợp đồng, không tự thay HTTP client/code tích hợp | 2 |
| Không cần chuyển toàn server MVC chỉ vì chọn WebClient | 1 |

Không yêu cầu liệt kê RestClient/OpenFeign hoặc chứng minh mô hình thread.

## Câu 3 — Tách hai hợp đồng (5 điểm)

**Trả lời đủ:** Sửa object/logic đọc response hãng để lấy totalFee thay amount, rồi map về fee trong response DTO local. Frontend vẫn nhận fee như đã hứa. Tách DTO giúp thay đổi provider không lan thẳng ra client, cho backend chọn field và giữ hợp đồng riêng.

| Ý được hỏi | Điểm |
|---|---|
| Sửa phần đọc/mapping phía backend theo field totalFee mới | 2 |
| Vẫn trả fee đúng ý nghĩa/đơn vị, giữ contract frontend | 1 |
| Giải thích DTO tách schema provider và API local, giảm phụ thuộc/lộ field không cần | 2 |

Chấp nhận mapping trong adapter, service hoặc mapper tùy boundary hợp lý; không bắt một vị trí class duy nhất. Không hỏi thiết kế ORM/entity hay kiểu dữ liệu tiền ở câu này.

## Câu 4 — Bắt đầu khác hoàn tất (5 điểm)

**Trả lời đủ:** Backend chưa có báo giá đã xác nhận nên không được tự tuyên bố thành công với 25000. Vì endpoint hứa trả kết quả cuối trong cùng response, cần đợi trong thời hạn hợp lý và kiểm kết quả nhận được hợp lệ trước khi trả success. Nếu không có kết quả hoặc lỗi, trả lỗi/trạng thái không lấy được báo giá theo contract, không bịa số tiền.

| Ý được hỏi | Điểm |
|---|---|
| Chỉ ra việc mới bắt đầu không chứng minh đã có báo giá; 25000 chưa có căn cứ | 2 |
| Cần nhận và kiểm kết quả hợp lệ trước success theo thiết kế của đề | 2 |
| Hết khoảng chờ thì báo thất bại/quá hạn phù hợp, không giả success | 1 |

Không bắt giải thích kỹ thuật chờ. Nếu đề xuất đổi sang API job, chỉ cho đủ khi cũng trả lời thiết kế hiện tại và nói rõ đó là **thay đổi hợp đồng**, không coi trả success giả là job hợp lệ.

## Câu 5 — Trust boundary và credentials (5 điểm)

**Trả lời đủ:** URL hãng do backend quản lý/chọn theo cấu hình tin cậy, API key lấy từ môi trường/kho cấu hình bí mật phù hợp. Frontend gửi postalCode/weightGrams và credential của mình để gọi shopcore, không chọn tùy ý đích backend sẽ gọi. Forward JWT ra ngoài có thể lộ credential và không phải credential hãng chấp nhận trong bài; URL tùy ý có thể lợi dụng backend để gọi nơi không được phép.

| Ý được hỏi | Điểm |
|---|---|
| Địa chỉ hãng do backend kiểm soát; key bí mật do backend giữ/cấu hình | 2 |
| Frontend gửi dữ liệu báo giá, không quyết định tùy ý URL/secret provider | 1 |
| Hiểu nguy cơ gửi credential user ra sai bên; hãng cần API key riêng | 1 |
| Hiểu nguy cơ dùng backend gọi tới đích không được phép khi tin URL tùy ý | 1 |

Không cần tên SSRF, cơ chế mạng sâu hoặc mã allowlist. Chỉ nói “không tiện” mà không nêu ranh giới/rủi ro chưa đủ điểm giải thích.

## Câu 6 — Dữ liệu và lỗi hai phía (5 điểm)

**Trả lời đủ:** A không đạt contract báo giá nên không tự biến thành phí 0; backend phát hiện/không dùng dữ liệu đó và báo lỗi tích hợp thích hợp. B là backend không được carrier chấp nhận API key, không phải bằng chứng user mất xác thực ở shopcore; cần kiểm credential/config của tích hợp và phản hồi lỗi dịch vụ phù hợp, không bắt user login lại vô ích.

| Ý được hỏi | Điểm |
|---|---|
| A: status 200 chưa đủ, response phải đạt contract | 1 |
| A: không trả phí 0 giả thành công, xử lý/báo lỗi kết quả không hợp lệ | 1 |
| B: phân biệt credential backend→carrier với token frontend→shopcore | 2 |
| B: hướng kiểm/sửa credential tích hợp và báo lỗi phù hợp thay yêu cầu user login lại | 1 |

Không bắt đúng mã 502/503 hay tên exception. Nếu nêu một policy status khác có lý do, chấm ý nghĩa; 200 giả thành công vẫn sai.

## Câu 7 — Chờ có giới hạn (5 điểm)

**Trả lời đủ:** Không thể chờ vô hạn vì user không có kết quả, request chờ chiếm tài nguyên và nhiều request có thể ảnh hưởng khả năng phục vụ. Cần giới hạn chờ và khi quá hạn báo không lấy được báo giá/timeout theo contract. Không có quote không chứng minh giá bằng 0; trả 0 khiến frontend hiểu sai kết quả kinh doanh.

| Ý được hỏi | Điểm |
|---|---|
| Nêu ảnh hưởng lên thời gian người dùng và tài nguyên/khả năng phục vụ | 2 |
| Giới hạn chờ, quá hạn phản hồi lỗi hoặc không lấy được báo giá rõ ràng | 2 |
| Không có kết quả không tương đương miễn phí; không trả 0 giả success | 1 |

Không yêu cầu số timeout, cách cấu hình hay tên thread. Chấp nhận cách nói “đợi mãi sẽ giữ request, làm các yêu cầu khác chậm” nếu đúng ý.

## Câu 8 — Local DB không điều khiển remote (5 điểm)

**Trả lời đủ:** Nhận định sai: provider đã thu tiền trong dữ kiện, rollback DB local không tự đảo hành động ở provider. Timeout chỉ nói backend không nhận được kết quả đúng hạn, không chứng minh chưa thu. Trước khi gửi lại, cần kiểm/đối soát trạng thái theo mã giao dịch và/hoặc cơ chế provider bảo đảm cùng một tác vụ không thu thêm lần nữa. Không tạo payment mới mù quáng khi chưa biết kết quả cũ.

| Ý được hỏi | Điểm |
|---|---|
| Nêu rollback chỉ ở DB local, không tự hoàn tác payment provider | 2 |
| Hiểu mất response/timeout không chứng minh payment chưa xảy ra | 1 |
| Đề xuất xác nhận trạng thái hoặc chống trùng có ý nghĩa, tránh thu lần hai | 2 |

Không cần nói tên idempotency. “Xem giao dịch cũ đã thu chưa rồi mới quyết định gửi lại, không tạo thêm lần thu mới ngay” đáp ứng hướng kiểm trạng thái. Khẳng định kiểm một lần luôn bảo đảm mọi race đã hết thì không được thêm điểm cho một guarantee không có, nhưng không bắt học đầy đủ concurrency ở câu này.

## Coverage và độ sâu

| Câu | Năng lực cần hiểu | Mục Lesson 01 | Không yêu cầu |
|---|---|---|---|
| 1 | Hai HTTP boundary, luồng/trách nhiệm, Repository khi cần | 1 | Thiết kế full app |
| 2 | Công cụ gọi HTTP khác tài liệu; MVC và client không buộc giống mô hình | 3 | Lịch sử framework hoặc internals |
| 3 | DTO/mapping và bảo vệ contract | 2, 6–7 | Viết class, ORM hoặc BigDecimal |
| 4 | Bắt đầu request khác nhận kết quả cuối hợp lệ | 7 | Mono, subscribe, scheduler |
| 5 | URL/credential do bên nào quản lý | 4 | Thuật toán SSRF/allowlist |
| 6 | Validate kết quả, phân biệt lỗi tích hợp và lỗi user | 2, 8 | Tên exception/mã lỗi local cố định |
| 7 | Giới hạn chờ, không giả dữ liệu thành công | 5, 8 | Các lớp timeout/buffer |
| 8 | Ranh giới rollback và nguy cơ side effect trùng | 9 | Saga/distributed transaction |

Tám rubric × 5đ = 40đ. Đủ 34/40 xác nhận kiến thức phạm vi đề mới; không lấy đó làm bằng chứng deliverable đã chạy hoặc hoàn tất cả M3-5.
