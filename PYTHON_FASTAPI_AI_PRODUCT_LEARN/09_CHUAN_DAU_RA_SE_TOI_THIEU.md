# Chuẩn đầu ra SE tối thiểu để làm sản phẩm Backend/AI

> Rà soát ngày 2026-11-24. Đây là bản đặc tả năng lực và nghiệm thu cho Agent, **không phải lesson/đề thi đã sinh**. Giữ 41 module (27 C/14 E), bổ sung phần thiết yếu vào module hiện có thay vì kéo dài khóa bằng nhiều tên công nghệ.

## 1. “Đủ SE” trong bộ này nghĩa là gì?

Mục tiêu là tự xây, kiểm tra, bàn giao và bảo trì **một backend nhỏ có người dùng và dữ liệu**, có thể tích hợp một model/provider AI. Người khác dựng lại được, dữ liệu có quyền truy cập, lỗi quan trọng được kiểm và có cách phục hồi.

Đây là mức đầu ra đề xuất cho phạm vi đó, không phải chứng chỉ SE hay bảo đảm làm được mọi loại software. Chưa bao quát frontend/UX hoàn chỉnh, mobile/desktop, embedded, hệ thống an toàn sinh mạng, compliance chuyên ngành hoặc hạ tầng quy mô lớn. Muốn làm sản phẩm thuộc những phạm vi đó phải bổ sung kỹ năng tương ứng.

**Điểm lý thuyết không thay được bằng chứng sản phẩm chạy.** Ngược lại, không cần thuộc toàn bộ internals, LeetCode khó, Kubernetes, Kafka, microservices hay AWS để chứng minh nền này.

Theo yêu cầu người gửi, đề mặc định khó, không chốt số câu cố định và được mở rộng vấn đề theo 02. Độ khó suy luận có thể cao trong phạm vi một backend nhỏ; không tự biến chuẩn nghiệm thu tối thiểu thành bắt triển khai hệ thống enterprise. Phần kiến thức mới ngoài bài được chấm riêng.

## 2. Kết quả kiểm bản khung ban đầu và phần đã vá

| Phát hiện | Mức thiếu ban đầu | Sửa ở đâu |
|---|---|---|
| DSA đều là tự chọn | Thiếu ràng buộc giữ lựa chọn cấu trúc/Big-O tối thiểu trong C | M0-1 L03; DSA sâu vẫn E |
| Có Git nhưng quy trình làm feature chưa rõ | Chưa buộc yêu cầu/acceptance criteria, review và conflict workflow | M0-5 L01/L03 |
| Có logs/errors nhưng thiếu cách tìm bug | Chưa rõ reproduce → giả thuyết → trace/breakpoint → kiểm sửa | M1-4 L03, M4-3 regression |
| Backup/restore đã được nhắc trong M2-3 | Thiếu yêu cầu restore thật trên DB thử, không phải thiếu hoàn toàn concept | M2-2 L03, M7-4 nghiệm thu |
| Upload/storage chủ yếu ở AWS E, URL client chưa có ranh giới | Thiếu nền xử lý file/quyền/giới hạn; SSRF khi nhận URL | M3-2 L03, M3-5 L02 |
| Có lock nhưng không có duy trì dependency | Thiếu đọc advisory/nâng version và kiểm regression | M0-5 L02, M4-2 |
| Core auth có thể ép cả JWT và OIDC | Gate thực hành chưa phân biệt thiết kế chọn dùng gì | M3-2/3/4 và quy tắc N/A bên dưới |
| Worker/queue phụ thuộc nhu cầu nhưng đầu ra dễ thành bắt buộc | Thiếu đường nghiệm thu cho tác vụ ngắn đồng bộ | M5-2 và gate G12 |
| Thi lại chỉ vá lỗ hổng | Chưa rõ giữ điểm cũ và thay bằng chứng mới theo rubric thế nào | 02/03, coverage theo tiêu chí, không cộng trùng |
| Có rất nhiều module nhưng chưa có chuẩn sản phẩm cuối | Chưa chỉ ra năng lực nào bắt buộc phải chứng minh | Ma trận G01–G16 và M7-4 |

Đây là nhận xét về **khung chương trình**, không phải nhận xét năng lực hay điểm của bất kỳ người học nào. Không tạo thêm lịch sử học giả vào 05.

## 3. Ma trận năng lực bắt buộc của tuyến C

Agent chỉ dùng các mục liên quan khi sinh từng lesson. Không nhét toàn bộ bảng này vào một bài/đề. Các từ “bằng chứng” dưới đây là yêu cầu để nghiệm thu về sau, chưa phải việc đã được làm.

| Gate | Năng lực | Module phụ trách | Bằng chứng tối thiểu khi hoàn tất sản phẩm |
|---|---|---|---|
| G01 | Hiểu yêu cầu và giới hạn | M0-5, M5-5 | Một feature có user/use case, input/output, dữ liệu/quyền, acceptance criteria và điều ngoài phạm vi trước khi code |
| G02 | Python và tư duy dữ liệu | M0-1/2 | Giải thích lựa chọn list/dict/set, chi phí vòng lặp và giới hạn memory; module/hàm có typing/lỗi/resource rõ |
| G03 | Dựng lại và sửa code theo workflow | M0-5 | Từ bản copy sạch, dựng env/dependency và chạy lệnh documented; diff nhỏ được review, biết resolve conflict/revert phù hợp mà không phá dữ liệu |
| G04 | Runtime/network cơ bản | M0-5, M1-1 | Phân biệt process/port, DNS/TLS/HTTP error, def/async và I/O/CPU; biết vị trí không được block/chia sẻ resource |
| G05 | API contract và client sử dụng được | M1-2/4, M3-1/5 | Request/response/error/paging ổn định; một client hoặc UI rất nhỏ gọi API theo contract, không cần khóa frontend riêng |
| G06 | DB và dữ liệu đúng | M1-3, M2-1/2 | Constraints, queries, transaction/rollback và một case đồng thời được kiểm; owner/timestamps/state được định nghĩa |
| G07 | Schema và phục hồi | M2-2/3 | Migration cho DB mới/cũ có dữ liệu; backup và restore vào DB thử riêng, kiểm nội dung sau restore; rollback app không bị gọi nhầm là rollback data |
| G08 | Danh tính và quyền | M3-2/3/4 | Một phương án auth thực sự hoạt động; từ chối không có credential/thiếu quyền/truy cập chéo user, có policy expiry/logout/khóa credential phù hợp |
| G09 | Input/file/network/secret an toàn | M1-4/5, M3-2/5 | Validation, giới hạn kích thước/rate/concurrency; không lộ secrets; file/URL dùng thì phải có policy theo G09 bên dưới |
| G10 | Debug và kiểm thay đổi | M1-4/6, M4-3 | Có bug tái hiện được, tìm đúng nguyên nhân, giữ regression; test API/DB/permission/failure quan trọng với dữ liệu cô lập |
| G11 | Giao tiếp dịch vụ/model có giới hạn | M3-5, M5-5 | Timeout, retry có điều kiện/idempotency, output validation; lỗi/provider quá tải không thành request treo hoặc phát sinh chi phí vô hạn |
| G12 | Execution model đúng lời hứa | M1-1, M5-2 | Tác vụ ngắn đồng bộ có budget và hành vi mất kết nối rõ; hoặc job/worker có trạng thái, owner, duplicate/restart policy tương xứng guarantee |
| G13 | Build, CI và release | M4-1/2 | Build/run từ môi trường sạch, CI có kết quả thật; release trên môi trường đích có config/health/restart/HTTPS nếu phơi Internet và smoke check sau release |
| G14 | Quan sát và vận hành | M4-4, M5-4 | Từ request/job ID truy ra lỗi; liveness/readiness đúng; chỉ số latency/error/queue/provider theo feature, không log dữ liệu nhạy cảm tùy tiện |
| G15 | Duy trì dữ liệu/dependency/chi phí | M0-5, M4-2, M5-5 | Có một lần đánh giá advisory/update có regression; policy retention/xóa, data owner và budget/quota cho feature; biết phần chưa giải quyết |
| G16 | Bàn giao và thay đổi tiếp | M6A-1, M7-4 | README/setup/API examples, sơ đồ vừa đủ, runbook/restore/release/giới hạn; người khác chạy lại được và hiểu một quyết định thiết kế |

### G09 — File và URL không bắt buộc phải biến thành một hệ thống storage lớn

- Nếu chỉ quản lý metadata/văn bản người dùng nhập: ghi rõ chưa hỗ trợ upload/import URL. Không làm endpoint đọc file/URL tùy ý “cho tiện”.
- Nếu nhận file: kiểm kích thước/loại theo feature, khóa storage do server kiểm soát, quyền upload/download, đường dẫn và cleanup/retention. Không tin filename/MIME client tự khai như bằng chứng đủ an toàn; nguy cơ parser/process phải được đánh giá theo loại file.
- Nếu fetch URL không tin cậy: kiểm destination/redirect/network policy và response budget; không coi validate chuỗi URL hoặc regex là toàn bộ biện pháp SSRF.
- Khi cần lưu file thật, local adapter có phạm vi/backup rõ là điểm học ban đầu; không cần bật S3 để học nguyên tắc. Backup DB metadata không tự backup file/model artifact.

Các nguyên tắc kiểm file và URL tham chiếu [OWASP File Upload](https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html), [OWASP SSRF Prevention](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html).

### G12 — Không ép queue khi không có yêu cầu về queue

Backend gọi provider đồng bộ trong timeout hữu hạn có thể phù hợp feature ngắn. Phải biết request fail/mất kết nối có nghĩa gì, retry có tạo tác dụng trùng không và tác vụ bên provider đã dừng hay chưa.

Nếu sản phẩm hứa xử lý lâu, báo trạng thái và sống qua restart thì phải có lưu trạng thái/execution model đáp ứng lời hứa. BackgroundTasks in-process không được mô tả là queue bền vững; worker phải có resource/transaction riêng. Xem [FastAPI BackgroundTasks](https://fastapi.tiangolo.com/tutorial/background-tasks/).

## 4. Gate có điều kiện và trạng thái trung thực

Mỗi gate có **Đạt bằng chứng**, **Còn thiếu** hoặc **N/A theo thiết kế**. N/A chỉ áp dụng phần tính năng không được chọn, không bỏ năng lực nền:

- Có một cách auth chạy thật là đủ mức tối thiểu; vẫn phải hiểu sự khác nhau giữa local JWT, session và OIDC. Không dùng OIDC thì phần tích hợp Google ghi N/A, không ghi “đã chạy Google”. Muốn sản phẩm dùng OIDC thì integration không được N/A.
- Không xử lý file/URL thì endpoint đó không được tồn tại và README nói rõ giới hạn; quyền dữ liệu, validation và giới hạn request vẫn bắt buộc.
- Không có job lâu/durability promise có thể không triển khai queue; vẫn phải hiểu trade-off và kiểm tác vụ đồng bộ có giới hạn.
- Không dùng cache/microservices/AWS không phải lỗ hổng nếu feature không cần; không xây chúng chỉ để làm đẹp sơ đồ.

Agent ghi lựa chọn kiến trúc với người học, phạm vi hỗ trợ, lý do N/A và bằng chứng thay thế trong hồ sơ sản phẩm. Không tự gán N/A để bỏ một phần làm chưa xong. 05 có thể ghi evidence/decision tương ứng khi thực sự phát sinh; bản khung ban đầu vẫn trống.

Đọc lý thuyết không phải N/A của kiểm chứng thực hành. Điểm ≥85% xác nhận kiến thức trong phạm vi bài được chấm; muốn nói **đủ nền thực hành cho phạm vi backend nhỏ đã chọn** phải có G01–G16 phù hợp thiết kế, không còn phần bắt buộc chưa được kiểm.

## 5. Những điều chặn nghiệm thu sản phẩm dù điểm bài viết cao

- Có thể đọc/sửa dữ liệu user khác hoặc client tự cấp quyền.
- Secrets/token/PII bị công khai qua response/log/repo, hoặc thực thi đầu ra model như lệnh tin cậy.
- Luồng ghi dữ liệu thiếu invariant/transaction cần thiết, mất dữ liệu mà không phát hiện, chưa kiểm restore dữ liệu cần giữ.
- Có đường nhận input/task/upstream response không giới hạn hợp lý theo tài nguyên/chi phí của sản phẩm.
- Claim job sống qua restart nhưng chưa có cơ chế/bằng chứng; claim revoke token tức thì nhưng thực tế chỉ xóa phía frontend.
- Chỉ chạy được trên máy tác giả, không có cách dựng lại/test/release hoặc không nói rõ việc gì chỉ mock.

Đây là điều kiện nghiệm thu feature tương ứng, không phải cớ tự thêm câu hỏi ngoài bài hoặc bóp điểm kiến thức đã làm đúng. Sửa vấn đề rồi kiểm lại bằng chứng đúng phạm vi.

## 6. Thứ tự thực hành để không làm xong lý thuyết rồi vẫn chưa có gì chạy

| Mốc tích lũy | Phạm vi nhỏ có thể chạy | Bổ sung sau, không hứa sớm |
|---|---|---|
| Sau M0 C | Hàm/module và môi trường tái tạo, acceptance criteria một feature | Chưa cần web/cloud |
| Sau M1 C | API metadata/DB và tests validation/rollback | Auth chưa dạy thì dùng dữ liệu thử, chưa mở cho người dùng thật |
| Sau M2 C | Schema migration, query/transaction và restore DB thử | Không tự gọi create_all là release migration |
| Sau M3 C | Một cách auth, quyền dữ liệu và provider adapter giả có failure budget | Provider thật/phí chỉ khi được chọn |
| Sau M4 C | Container/CI, debug/regression, một release tái tạo và logs | Chưa tự tuyên bố public production nếu chỉ chạy local |
| Sau M5 C và M6A-1 | Execution model đúng nhu cầu, đo/giới hạn lỗi/chi phí, refactor có kiểm | Queue/cache/RAG/agent tools theo feature thật |
| M7-4 L01/L02 | Ghép bằng chứng G01–G16 và bàn giao cho người khác chạy | Phần chưa làm phải được ghi rõ |
| M7-4 L03 | Tổng kết đúng thực tế rồi lời chúc theo 08 | Không thêm khóa mới sau đoạn đóng khóa |

Tổng hợp gate vào hồ sơ nghiệm thu chỉ khi bắt đầu làm sản phẩm, không sinh bảng “đạt” rỗng để trang trí. Có thể ghi trong README/runbook của aiproduct thay vì tạo hệ thống quản lý mới.

## 7. Căn cứ và giới hạn của lần rà soát

Đã rà cả roadmap 41 module và các file điều khiển: scope/tiên quyết, đường học C/E, cách sinh bài/đề, chấm một phần/thi lại, snapshot, tiến độ trống và lesson cuối. Có một lượt đọc độc lập để tìm mâu thuẫn gate và phần chưa rõ. Đây là audit chương trình trên giấy; chưa có lesson thật, project hay hành vi runtime để kiểm thử.

Nguồn đối chiếu các điểm thiết yếu: [GitHub PR reviews](https://docs.github.com/en/pull-requests/reference/pull-request-reviews), [Python debugger](https://docs.python.org/3/library/pdb.html), [PostgreSQL dump/restore](https://www.postgresql.org/docs/current/backup-dump.html), [FastAPI deployment concepts](https://fastapi.tiangolo.com/deployment/concepts/), [PyPA pip-audit và giới hạn](https://github.com/pypa/pip-audit). Scan dependency là một tín hiệu về lỗ hổng đã biết, không thay review thiết kế/code.

Đánh giá: **khung sau sửa có coverage phù hợp cho mục tiêu backend nhỏ phục vụ sản phẩm AI**, nếu lesson sinh sau thực sự dạy/kiểm đủ phạm vi và người học có bằng chứng thực hành. Không thể bảo đảm năng lực chỉ bằng số module, điểm viết hoặc việc đã copy bộ khung.
