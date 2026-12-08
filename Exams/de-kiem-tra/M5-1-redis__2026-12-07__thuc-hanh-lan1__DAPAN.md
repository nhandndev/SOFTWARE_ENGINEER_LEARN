# M5-1 · Bài giải và rubric Redis theo luồng triển khai

Tổng **40đ**, đạt **34đ**. Chấm theo ý nghĩa. Mỗi bullet có điểm độc lập. Không trừ lỗi câu chữ nếu luồng và điều kiện đúng. Câu trả lời gọi lỗi timeout là cache miss, dùng key lẫn trang hoặc gửi plaintext vào endpoint yêu cầu TLS chỉ nhận điểm các ý độc lập trả lời đúng.

## Câu 1 — 5đ

- **1đ** A là miss vì key chưa có.
- **2đ** Spring interceptor gọi body method, Java đọc nguồn, rồi proxy ghi kết quả kèm TTL. Nêu đúng đọc nguồn 1đ, ghi kèm TTL 1đ.
- **1đ** B hit, trả từ Redis và bỏ qua body.
- **1đ** C miss sau expiry, chạy body và nạp lại key.

## Câu 2 — 5đ

- **1đ** String để đọc/ghi nguyên JSON danh sách.
- **1đ** Hash hỗ trợ cập nhật một field thông qua HSET.
- **3đ** Mỗi giá trị đúng 1đ. 19 là còn 19 giây. -2 là key vắng mặt. -1 là key tồn tại và không đặt expiry.

## Câu 3 — 5đ

- **1đ** Cache detail và list là hai bản riêng, nên xóa detail vẫn có thể thấy giá cũ trong list.
- **2đ** Chỉ invalidate list sau DB commit thành công. Chỉ nói xóa list: 1đ. Gắn đúng commit, kể cả rollback: đủ 2đ.
- **1đ** GET miss, đọc giá mới từ DB và ghi lại bản mới kèm TTL.
- **1đ** Key all làm các trang/query chồng nhau. Key cần phân biệt các tham số làm thay đổi kết quả.

## Câu 4 — 5đ

- **2đ** A qua Spring proxy và dùng cache nếu các điều kiện của đề đúng.
- **2đ** B gọi trực tiếp cùng instance nên proxy mặc định không intercept.
- **1đ** Tách cached method thành một bean được inject rồi gọi qua bean đó. Giải pháp tương đương hợp lý vẫn nhận điểm.

## Câu 5 — 5đ

- **2đ** Đối chiếu username/password của đúng database, không lẫn credential Console hoặc endpoint DB khác. Đúng mỗi thông tin 1đ.
- **1đ** Dùng dữ liệu giả vì Free Essentials của lab không hỗ trợ TLS.
- **2đ** Hai bằng chứng độc lập, mỗi ý 1đ. Key JSON có TTL để thấy ghi cache. GET lặp cùng dữ liệu và không có SOURCE_READ mới để thấy hit.

## Câu 6 — 5đ

- **1đ** Test từ EC2 nằm trong VPC có đường tới cache.
- **2đ** Cache SG inbound TCP 6379 (1đ) từ app SG (1đ).
- **2đ** Nêu cách phân biệt. Timeout kiểm DNS/route/SG, handshake kiểm TLS/hostname, WRONGPASS/NOAUTH kiểm token/user. Đủ ba lớp 2đ, đúng hai lớp 1đ.

## Câu 7 — 5đ

- **1đ** Hai lượt differ mạng/vị trí chạy và trạng thái cold–warm.
- **2đ** Giữ cùng môi trường và workload, so bật/tắt cache, tách cold/warm. Cùng môi trường/workload 1đ, so bật/tắt và tách cold/warm 1đ.
- **1đ** Hai chỉ số có ích, mỗi chỉ số 0,5đ. Ví dụ p95, hit rate, DB query count hoặc source reads của demo.
- **1đ** Redis outage có thể dồn tải về DB, làm tăng latency hoặc quá tải pool nếu dùng fallback không giới hạn.

## Câu 8 — 5đ

- **2đ** Đổi endpoint/port theo AWS (1đ), TLS bật và dùng auth AWS (1đ).
- **1đ** Node-based cluster mode disabled dùng một endpoint kiểu standalone trong lab; cluster mode enabled cần client cấu hình xử lý topology.
- **2đ** Xóa cache nếu tạo riêng (1đ), kiểm EC2 và tài nguyên liên quan còn tính phí như EBS, IP công cộng hoặc snapshot lab (1đ).

