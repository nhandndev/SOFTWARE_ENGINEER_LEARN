# Đáp án và rubric · M3-5 Lesson 01 · Đề mới lần 2

**Đề:** [8 tình huống TU_DUY_RONG](M3-5-openapi-client__2026-11-25__lesson1-lan2.md). **Bài học:** [Lesson 01 viết lại ngày 25/11/2026](../../Notes/M3_API_Security/M3_5_OpenAPI_Client/LESSON_01_WEBCLIENT_EXTERNAL_API_FLOW.md).

8 câu × 5 = **40 điểm**, đạt từ **34/40**. Điểm chuẩn hóa = điểm thô / 40 × 100. Không làm tròn kết quả dưới 85 thành đạt. Rubric chốt theo đề này, không lấy tiêu chí đề cũ hoặc Lesson 02–04 làm điều kiện ẩn.

Chấm ý nghĩa đã viết. Không tự bổ sung ý học viên chưa nói; không trừ lỗi gõ, thiếu imports/operator name khi đã giải thích đúng cơ chế. Phương án khác có căn cứ được tính ở ý tương ứng. Sai bản chất bị trừ phần rubric liên quan, không áp luật bí mật “sai một câu trượt cả đề”. Bài chưa đủ 8 câu là kết quả tạm.

## Câu 1 — Vai trò và đường đi (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| Luồng frontend → Controller → Service → CarrierClient → carrier và response về qua mapping | 2 |
| Phân biệt request inbound/outbound; shopcore là server ở A, client ở B | 1 |
| Repository local phục vụ persistence; không dùng nhãn Repository cho HTTP adapter trong thiết kế bài | 1 |
| Feature này không cần DB thì không ép Repository; chỉ thêm khi thật sự cần dữ liệu local | 1 |

**Giải thích:** Service điều phối báo giá; CarrierClient biết URL/header/response remote; Service/mapper chuyển kết quả sang response local. Carrier là hệ thống độc lập qua mạng. Nếu cần đọc địa chỉ đã lưu, có thể dùng Repository cho phần đọc đó, bên cạnh client HTTP. Đúng ba tầng không có nghĩa mọi request phải chạm DB.

**Lỗi thường gặp:** chỉ kể Controller → Service → Repository mà không mô tả HTTP outbound; hoặc cho rằng client HTTP thay toàn bộ tầng Service.

**Ôn:** bài học mục 1–2.

## Câu 2 — Công cụ và mô hình server (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| MVC inbound và HTTP client outbound là hai lựa chọn độc lập; dùng WebClient không bắt đổi server | 2 |
| Giữ WebClient xuyên bộ bài vì roadmap đã chọn, không kết luận nó luôn tốt nhất | 1 |
| Phân biệt lựa chọn khác: Feign declarative interface hoặc RestClient imperative, có lý do phù hợp | 1 |
| OpenAPI mô tả hợp đồng, không tự thực thi lời gọi carrier/bảo mật runtime | 1 |

**Giải thích:** Có thể giữ Controller MVC đồng bộ và dùng WebClient bên trong adapter gọi carrier. Khi block để lấy kết quả, request MVC vẫn đồng bộ. RestClient có thể phù hợp app imperative; Feign có mô hình interface khai báo. Đề không buộc học cả hai nhánh hoặc đổi stack mới được điểm. Không cần kể lịch sử OpenFeign để lấy điểm. OpenAPI được học riêng để mô tả API, không phải phương thức gọi HTTP thay client.

**Lỗi thường gặp:** chọn WebFlux chỉ vì thêm dependency client; cho rằng Swagger UI/OpenAPI tự chạy logic backend.

**Ôn:** mục 3, 7.3.

## Câu 3 — Hai hợp đồng và hai DTO (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| Có DTO/provider adapter riêng để decode response carrier | 1 |
| Service/mapper chuyển amount hoặc totalFee thành fee, giữ currency, thêm provider local | 1 |
| Sửa DTO/adapter/mapping remote, giữ contract frontend vì đề đã xác nhận nghĩa/đơn vị không đổi | 1 |
| Không trả payload remote/Entity trực tiếp; giải thích sự phụ thuộc schema hoặc rò field/trách nhiệm | 1 |
| BigDecimal tránh vấn đề biểu diễn thập phân của double cho tiền; vẫn phải hiểu đơn vị/currency | 1 |

**Giải thích:** Client decode totalFee theo schema mới rồi chuyển về dữ liệu mà nghiệp vụ local hiểu. Frontend vẫn nhận fee/currency/provider nếu backend vẫn đáp ứng đúng nghĩa hợp đồng cũ. Việc tách DTO không tự sửa semantic change; trong tình huống này provider đã xác nhận nghĩa không đổi. Product Entity mô hình hóa persistence của sản phẩm, không phải response của carrier.

**Lỗi thường gặp:** frontend phải đổi chỉ vì backend gọi một thư viện khác; hoặc BigDecimal tự chứng minh số tiền/currency hợp lệ.

**Ôn:** mục 2, 6.

## Câu 4 — Chuẩn bị pipeline, chạy và chờ (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| A chỉ chuẩn bị pipeline WebClient, theo giả định chưa subscribe nên chưa lấy được báo giá | 1 |
| B subscribe nhưng trả ngay; không bảo đảm nhận/xử lý kết quả trước response | 1 |
| Dùng boundary đồng bộ chờ kết quả với giới hạn, ví dụ getQuote gọi block(Duration) | 1 |
| Thread gọi trong luồng MVC vẫn chờ; không gọi đây là nonblocking end-to-end | 1 |
| Không block trên reactive event loop; return pipeline đúng cho framework là mô hình khác | 1 |

**Giải thích:** Mono là biểu diễn kết quả bất đồng bộ có thể có giá trị/rỗng/lỗi. A chưa có kết quả. B có thể đã bắt đầu call, nhưng return String success không chờ body và cũng không bảo đảm error mapping trước khi trả frontend. Trong nhánh MVC của bài, chờ có giới hạn tại adapter là lựa chọn có chủ đích; phải xử lý lỗi trước khi tuyên bố success. Không cần nêu tên thread hoặc scheduler cụ thể.

**Lỗi thường gặp:** “thêm subscribe là đã đồng bộ”; “WebClient nonblocking nên block không giữ thread”.

**Ôn:** mục 7.1–7.3.

## Câu 5 — Credential, URL và redirect (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| Không forward JWT/cookie inbound tùy tiện; credential/audience/trust boundary khác | 1 |
| Carrier cần X-Api-Key riêng; lấy config/env/secret phù hợp, không hard-code/log secret | 1 |
| Host do server quản lý; full URL user điều khiển gây SSRF tới mạng backend truy cập được | 1 |
| CORS trình duyệt không chặn thay cho kiểm soát outbound backend | 1 |
| Không tự theo redirect trong cấu hình bài để tránh đổi host/lộ credential; query theo contract | 1 |

**Giải thích:** Frontend chỉ chọn giá trị input được phép. Backend dùng base URL tin cậy và credential tích hợp riêng. Nếu backend có quyền gọi một host nội bộ thì URL do user chọn có thể biến nó thành cầu nối vào host đó. URL-encoding chỉ xử lý biểu diễn giá trị, không phải chính sách tin cậy host. Với token delegation hợp lệ ở thiết kế khác, cần hợp đồng rõ; đề này không có delegation.

**Lỗi thường gặp:** HTTPS hoặc CORS là đủ để chống SSRF; copy nguyên Authorization để “khỏi đăng nhập hai lần”.

**Ôn:** mục 4–5.

## Câu 6 — Status, decode và dữ liệu nghiệp vụ (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| A map thành fee=25000, currency=VND, provider=demo-carrier | 1 |
| B decode được nhưng field null vi phạm contract, cần validation response | 1 |
| C là empty result; phải phát hiện và từ chối coi là báo giá hợp lệ | 1 |
| B/C theo policy là lỗi upstream/502, không fee=0 hoặc success giả | 1 |
| D là lỗi credential backend với provider, không chứng minh JWT frontend sai; phân loại/map thành lỗi tích hợp thay vì forward 401 | 1 |

**Giải thích:** Hợp đồng báo giá yêu cầu body hợp lệ với các field bắt buộc. `{}` không tương đương amount=0; body rỗng cũng không nói miễn phí. Nếu amount thực sự bằng 0 và currency hợp lệ theo contract thì mới có thể là quote hợp lệ; không suy ra 0 từ thiếu dữ liệu. Với D, log/quan sát đã che secret và kiểm cấu hình carrier là hướng điều tra, không bắt người dùng đăng nhập lại. Đề không yêu cầu thuộc tên exception.

**Lỗi thường gặp:** status 200 là đủ; DTO decode được là đã validate; mọi 401 đều cùng ý nghĩa ở hai HTTP boundary.

**Ôn:** mục 2, 6, 8.

## Câu 7 — Ba loại giới hạn (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| Connect 300 ms không bắt lần treo body sau khi đã kết nối xong ở 100 ms | 1 |
| block 1200 ms giới hạn khoảng chờ pipeline tại boundary, rồi lỗi thay vì chờ đủ 5 giây | 1 |
| Không phải deadline toàn inbound MVC; chưa bao DB/validation/serialize và không cần tính chính xác từng ms | 1 |
| Buffer 64 KiB hạn chế gom body trong RAM/codec; không phải timeout | 1 |
| Timeout/cancellation không chứng minh provider chưa làm gì hoặc chắc chắn đã dừng | 1 |

**Giải thích:** Hai timeout bảo vệ các giai đoạn khác nhau. Trong dữ kiện đề, kết nối đã xong trước mốc connect timeout nên lần treo đọc body không do giới hạn 300 ms xử lý. Boundary giới hạn chờ khoảng 1200 ms từ lúc block bắt đầu; đây là budget chờ trong client, không phải bảo đảm đồng hồ chính xác tuyệt đối hay kết thúc toàn bộ tác vụ remote. Không đòi học viên thuộc wrapper exception của block(Duration).

**Lỗi thường gặp:** cộng 300+1200 mặc định thành deadline API; hoặc timeout khiến remote tự rollback.

**Ôn:** mục 5, 7, 8.

## Câu 8 — Local transaction và tác vụ remote (5 điểm)

| Ý cần chứng minh | Điểm |
|---|---:|
| Sau khi đã đọc DB, chờ network trong transaction có thể giữ connection/lock lâu và ảnh hưởng request khác | 1 |
| DB rollback không rollback payment đã commit bên provider | 1 |
| Timeout có thể là mất response sau thành công; retry payment mới có nguy cơ thu lần hai | 1 |
| Cần idempotency theo contract provider và tra cứu/đối soát mã tác vụ để xử lý trạng thái chưa chắc chắn | 1 |
| Giảm khoảng transaction không cần thiết, kiểm lại dữ liệu khi ghi; compensation phù hợp nếu nghiệp vụ yêu cầu | 1 |

**Giải thích:** Hai hệ thống có commit và trạng thái riêng. Backend mất phản hồi không đồng nghĩa payment chưa xảy ra. Có thể dùng định danh/idempotency key cho cùng một tác vụ theo đúng khả năng của provider và đối soát trước khi tạo giao dịch mới. Tách transaction local cần xem race/concurrency, không chỉ xóa annotation rồi mặc định an toàn. Không yêu cầu tên Saga hoặc code distributed transaction.

**Lỗi thường gặp:** local rollback hoàn tác tất cả; auto retry mọi lỗi là tăng độ tin cậy.

**Ôn:** mục 9.

## Đối chiếu coverage

| Câu | Năng lực | Mục bài học |
|---|---|---|
| 1 | Theo dấu hai request, phân biệt HTTP adapter và Repository | 1–2 |
| 2 | Chọn công cụ và tách mô hình client/server/docs | 3, 7.3 |
| 3 | Giữ contract frontend qua DTO/mapping | 2, 6 |
| 4 | Phân biệt pipeline, subscription và chờ đồng bộ | 7 |
| 5 | Hiểu credential boundary, SSRF, CORS và redirect | 4–5 |
| 6 | Không nhầm 200/decode với response hợp lệ | 6, 8 |
| 7 | Connect timeout, thời gian chờ, buffer và kết quả remote | 5, 7–8 |
| 8 | Không nhầm local rollback với remote rollback | 9 |

Khi chấm phải giữ bài làm gốc, lưu snapshot và nhận xét theo quy trình. Không tự đánh dấu module/deliverable hoàn tất từ việc soạn đề hoặc đạt riêng bài lý thuyết này.
