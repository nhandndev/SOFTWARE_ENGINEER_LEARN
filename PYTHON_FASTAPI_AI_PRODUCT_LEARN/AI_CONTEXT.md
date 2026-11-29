# Context dùng chung cho Agent

## Người học và mục tiêu

- Đang học AI/ML và muốn bổ sung SE/Backend để đưa kiến thức/mô hình thành sản phẩm sử dụng được.
- Trình độ Python ngoài notebook, HTTP, DB, Git, cloud: **chưa xác định**, không suy ra từ nhãn “học AI”.
- Giờ/tuần, ngày bắt đầu, ngân sách và nền nghề nghiệp: chưa cung cấp. Không sao chép profile hoặc lịch của chủ repo nguồn.
- Ưu tiên hiểu rộng, nắm bản chất; đào sâu đúng chỗ như quyền dữ liệu, transaction, async, timeout, chi phí và kiểm chứng. Không chạy theo độ phức tạp kiến trúc hoặc phỏng vấn thuật toán trước sản phẩm.

Mức “đủ SE” của khóa được ràng buộc bởi [09](09_CHUAN_DAU_RA_SE_TOI_THIEU.md): backend nhỏ xây/kiểm/chạy/bảo trì được, không phải mọi loại software. Requirements/acceptance criteria, data structures/chi phí, terminal/network, review/debug, dependency updates và backup/restore nằm trong tuyến C. Không dùng việc DSA sâu/AWS là E để bỏ những phần tối thiểu đó.

## Stack mục tiêu

Python và type hints → Git/môi trường/packaging → HTTP/ASGI → FastAPI + Pydantic → PostgreSQL/SQLAlchemy → Alembic → auth/contracts → tests → Docker/CI/observability/deploy → jobs/AI integration.

Chọn Python đang được hỗ trợ và các phiên bản thư viện tương thích khi bắt đầu project; ghi lại lựa chọn. SQLAlchemy dùng API hiện đại theo release series thực tế, Pydantic không trộn cú pháp cũ/mới vô giải thích. Không tự gọi URL `latest` hoặc `/20/` là phiên bản dự án.

Giữ một workflow môi trường/dependency/lock nhất quán; `pyproject.toml` không tự thay thế chức năng lock. Bắt đầu DB **sync** cho dễ hiểu, dùng đường thực thi phù hợp để tránh chặn event loop; chuyển async DB khi có lý do và đã dạy các ranh giới đó. Không trộn Session/AsyncSession hay dùng chung một session cho các request/task đồng thời.

## Style bài học

Tiếng Việt có dấu. Một feature nhỏ xuyên bài, đủ giả định, input → xử lý → output. Sơ đồ phải giải thích từng mũi tên. Đọc code được và hiểu lỗi quan trọng hơn thuộc imports/API internals. Cần code mẫu thì cho đủ model/schema/dependency/context để đọc, không đưa vài dòng rồi hỏi “mọi lỗi”.

Mỗi lesson có phần “phải hiểu” và “tra cứu khi cần”. Có nguồn chính thức liên quan và video đã xác minh hoặc cụm từ tìm kiếm ghi rõ chưa xác minh. Không bịa khóa học. Đề mặc định khó, không giới hạn số câu cố định, kiểm vận dụng/liên kết/phản biện và mở rộng vấn đề theo 02. Phần chính dùng kiến thức đã học và dữ kiện đủ; được thêm phần kiến thức mới có nhãn, nền cần thiết và điểm riêng, không lén thêm vào rubric phần chính.

Người học có thể hiểu ý nhưng diễn đạt chưa chuẩn. Chấm đúng nội dung đã viết, chỉ rõ đúng gì/thiếu gì/lệch gì và một bản trả lời hoàn chỉnh. Học lại bám câu sai và câu chưa làm, không giao lại cả khóa nếu chỉ hổng một điểm.

## Sản phẩm xuyên suốt: `aiproduct`

Đây là tên/contract dự kiến, **chưa có code**. Sản phẩm tham chiếu: API quản lý tài liệu cá nhân và yêu cầu xử lý AI. Feature tích lũy:

1. Quản lý tài liệu/metadata bằng CRUD, filter, sort, pagination.
2. Lưu PostgreSQL, constraint, transaction và migrations.
3. User đăng nhập; ownership/tenant boundary khi áp dụng; không cho đọc tài liệu người khác.
4. Tạo processing job, theo dõi pending/running/succeeded/failed; model provider giả trước để học không tốn tiền.
5. Adapter gọi provider thật khi người học chọn; timeout, giới hạn input/output, structured output validation và lỗi upstream.
6. Job bền vững nếu yêu cầu phải sống qua restart; worker/retry/idempotency và quota/budget khi tích hợp.
7. Test ranh giới quan trọng, logs không lộ dữ liệu/secret, health, Docker, CI và cách triển khai.

Phạm vi feature phải được chốt theo nhu cầu thật: metadata/text-only thì chưa claim upload/file parsing; một cách auth hoạt động là đủ, không bắt xây cả local JWT và provider login. Tác vụ ngắn có giới hạn có thể xử lý đồng bộ; nếu hứa xử lý job lâu/sống qua restart thì durability không được bỏ. Module công nghệ không dùng có evidence thay thế theo 09, không tự giả đã thực hành.

Không dạy lại toán/huấn luyện model từ đầu. Không coi RAG/vector DB/agent framework là bắt buộc để học CRUD; chỉ thêm khi feature yêu cầu, có chất lượng truy hồi/evaluation/quyền dữ liệu rõ. Đầu ra model và tool call là dữ liệu cần kiểm, không là lệnh tin cậy.

## Những điều Agent phải phân biệt

- Python type hints không tự validate mọi dữ liệu runtime; schema Pydantic không phải ORM entity.
- FastAPI Depends/lifespan không phải Spring bean container/proxy transaction.
- Session DB, flush/commit, serialization/lazy loading phải dạy theo SQLAlchemy thực tế.
- Alembic revisions/graph/autogenerate không phải Flyway V/R/checksum/repair.
- `async def` không biến SDK sync/CPU inference thành non-blocking; concurrency không tự tăng compute throughput.
- BackgroundTasks chạy trong app không phải hàng đợi bền vững qua crash/redeploy.
- JWT không tự thu hồi; OAuth2/OIDC không tự cấp quyền nội bộ; CORS không là authentication.
- Provider API key là credential của hệ thống, không phải cơ chế đăng nhập/phân quyền người dùng của sản phẩm.

## Tiếp tục giữa các Agent

State chuẩn nằm trong 05 và file bài làm/snapshot; roadmap là phạm vi chuẩn. Nếu nhận xét cũ mâu thuẫn với bài mới lưu, đọc bản mới và chấm lại, giữ snapshot cũ. Không dựa riêng vào ký ức chat. Không ghi secret vào context.

Các tên Nguyên, Ban, Hùng, Tô Dân, chị Tâm chỉ dành cho lời chúc theo [08](08_PROMPT_LESSON_CUOI.md), không phải thông tin tiến độ của người đang dùng bản này.
