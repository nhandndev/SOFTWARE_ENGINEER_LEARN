# Roadmap SE cho người học AI · Python → FastAPI → sản phẩm

> **Chỉ là outline, chưa có bài học chi tiết.** 41 module: 27 cốt lõi (C), 14 mở rộng (E). Mỗi module có 2–3 lesson dự kiến, không tạo file lesson ở bước khởi tạo. Mọi checklist ban đầu chưa được xác minh.

## Hai cách đi trong cùng một roadmap

- **Tuyến sản phẩm C:** theo thứ tự M0 → M1 → M2 → M3 → M4 → M5 → M6A → M7, chỉ lấy module đánh dấu C; M7-4 kết thúc khóa. Các phần M5-2/M5-5 là nơi ghép AI vào nền backend, không dạy lại ML cơ bản.
- **Tuyến mở rộng E:** DSA, patterns sâu, kiến trúc phân tán, Redis và AWS theo nhu cầu. E không là điều kiện mặc định để hoàn tất tuyến C, trừ khi sản phẩm chủ động chọn dùng nó. Không nói đã học E khi chỉ đi C.
- Chưa biết lịch/nền đầu vào, nên chưa chốt số tuần/giờ. Agent ước lượng từng lesson khi biết nền người học và thời gian thực tế; không dùng lịch của người khác.
- Tiên quyết viết “nền C trước đó” là module C trước trong thứ tự này. M1-3 dạy SQL tối thiểu để đọc ORM; M2-1 hệ thống hóa SQL/Index sâu hơn, không bắt học lùi hết M2 trước M1.
- Nền SE tối thiểu và bằng chứng kết thúc tuyến sản phẩm được định nghĩa ở [09_CHUAN_DAU_RA_SE_TOI_THIEU.md](09_CHUAN_DAU_RA_SE_TOI_THIEU.md). DSA sâu/AWS có thể tự chọn, nhưng chọn cấu trúc dữ liệu, debug, quyền dữ liệu và phục hồi dữ liệu không được bỏ theo.
- Cho phép mượn phần setup/env trong M0-5 và M1-5 khi lesson trước cần chạy; giới thiệu ngắn và ghi mục sẽ học lại có hệ thống. Ownership tests ở M1-6 chỉ dùng fixture/principal giả rõ ràng nếu auth chưa được dạy; kiểm credential thật nằm ở M3. Không hỏi kiến thức chưa dạy để ép đúng thứ tự chương.

## Quy tắc hoàn tất

Mỗi lesson bắt buộc đạt kiến thức ≥85%; checklist nào chưa được kiểm vẫn để trống. Module hoàn tất khi kiến thức và đầu ra áp dụng cho thiết kế đã được xác minh. Đầu ra có điều kiện không áp dụng phải có lựa chọn kiến trúc và bằng chứng thay thế theo 09, không được tự skip rồi coi là đã triển khai. Nếu người học chỉ đọc mà chưa có bằng chứng tương ứng, ghi riêng đã đạt kiến thức/thực hành còn thiếu. Soạn sẵn lesson hoặc đề không đổi trạng thái đang học.

Mỗi mục dưới là **đặc tả để Agent sinh bài sau này**: mục tiêu, phạm vi, lesson outline, đầu ra và nguồn. Không coi phần outline ngắn là nội dung đã giảng.

## M0-1 · Python hiện đại cho backend
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M0-1-python-modern` · **Tiên quyết:** biết lập trình cơ bản; chưa có thì bổ sung nhập môn nhỏ trước.
**Mục tiêu:** chuyển từ notebook rời rạc sang module/hàm có hợp đồng rõ.
- [ ] Collections, mutability, copy/default argument; chọn list/dict/set và Big-O cơ bản, tránh scan lặp/đọc toàn bộ dữ liệu vô hạn.
- [ ] Functions, modules, imports, exceptions và context manager.
- [ ] Type hints/Optional, dataclass; phân biệt kiểm kiểu và runtime validation.
- [ ] Iterators/generators và quản lý tài nguyên khi đọc file.
**Lesson:** L01 — dữ liệu, hàm và lỗi; L02 — typing/module/context manager; L03 — generator, lựa chọn cấu trúc/chi phí và feature xử lý metadata.
**Đầu ra:** module nhỏ xử lý metadata có input/output/lỗi rõ; chưa cần FastAPI.
**Để sau:** metaclass, descriptor sâu. **Nguồn:** [Python Tutorial](https://docs.python.org/3/tutorial/), [typing](https://docs.python.org/3/library/typing.html).

## M0-2 · OOP, SOLID và thiết kế Python vừa đủ
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M0-2-oop-solid` · **Tiên quyết:** M0-1.
**Mục tiêu:** tách nghiệp vụ khỏi provider/IO mà không dựng tầng hình thức.
- [ ] Encapsulation, composition và inheritance có điều kiện.
- [ ] SOLID qua thay đổi feature, không học thuộc khẩu hiệu.
- [ ] Callable/Protocol/ABC khi cần boundary.
- [ ] Dependency injection tường minh và adapter provider giả.
**Lesson:** L01 — trách nhiệm và composition; L02 — boundary, strategy và dependency thay được.
**Đầu ra:** thay provider giả mà không đổi phần nghiệp vụ tương ứng.
**Để sau:** DI container phức tạp. **Nguồn:** [Python classes](https://docs.python.org/3/tutorial/classes.html), [typing](https://docs.python.org/3/library/typing.html).

## M0-3 · DSA I thực dụng
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M0-3-dsa-basic` · **Tiên quyết:** M0-1.
**Mục tiêu:** chọn cấu trúc dữ liệu và hiểu chi phí thao tác thường dùng.
- [ ] Big-O và trade-off bộ nhớ/thời gian.
- [ ] list/dict/set/deque và chi phí lookup/insert.
- [ ] Stack/queue, sort và binary search.
- [ ] Edge cases, dữ liệu trùng/rỗng và chọn key.
**Lesson:** L01 — cấu trúc và Big-O; L02 — tìm/sắp xếp và tình huống API.
**Đầu ra:** giải thích và kiểm chứng lựa chọn cấu trúc trên bài nhỏ.
**Để sau:** competitive programming. **Nguồn:** [Data structures](https://docs.python.org/3/tutorial/datastructures.html).

## M0-4 · DSA II cây, đồ thị và heap
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M0-4-dsa-tree-graph` · **Tiên quyết:** M0-3.
**Mục tiêu:** nhận diện bài traversal, dependency và top-k.
- [ ] Tree/graph representations, visited và chu trình.
- [ ] BFS/DFS và recursion depth.
- [ ] Heap/priority queue và top-k.
- [ ] Complexity và tình huống dependency graph.
**Lesson:** L01 — traversal; L02 — heap/top-k và giới hạn thuật toán.
**Đầu ra:** diễn giải thuật toán trên dữ liệu nhỏ, kiểm edge case.
**Để sau:** thuật toán đồ thị nâng cao. **Nguồn:** [heapq](https://docs.python.org/3/library/heapq.html).

## M0-5 · Git, môi trường và dependency Python
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M0-5-git-python-tooling` · **Tiên quyết:** M0-1 cơ bản; có thể làm trước M0-2 khi cần setup.
**Mục tiêu:** người khác dựng lại môi trường và hiểu thay đổi qua Git.
- [ ] Git branch/commit/diff/merge, PR/review và xử lý conflict; ignore và không commit secret.
- [ ] venv/interpreter; terminal, path/working directory, env, process/port/exit code, quyền file tối thiểu; notebook kernel không mặc nhiên là interpreter app.
- [ ] pyproject, dependency groups và lock/reproducibility theo một workflow; đọc advisory, đánh giá dependency và nâng version/lock với regression checks.
- [ ] Yêu cầu nhỏ → acceptance criteria → issue/branch → thay đổi/test → review/merge; chạy app/test/lint bằng lệnh được tài liệu hóa.
**Lesson:** L01 — Git, terminal và môi trường; L02 — packaging/lock và hướng dẫn chạy; L03 — yêu cầu, acceptance criteria và review một thay đổi nhỏ.
**Đầu ra:** khung aiproduct khi người học yêu cầu, có workflow tái tạo được; một thay đổi có tiêu chí trước khi code, diff và review (local/self-review nếu chưa dùng GitHub).
**Để sau:** phát hành thư viện công khai. **Nguồn:** [PyPA pyproject](https://packaging.python.org/en/latest/guides/writing-pyproject-toml/), [Git book](https://git-scm.com/book/en/v2).

## M1-1 · HTTP, ASGI, Depends và vòng đời app
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M1-1-dependencies-lifespan` · **Tiên quyết:** M0 C.
**Mục tiêu:** hiểu request vào app, dependency và tài nguyên sống bao lâu.
- [ ] HTTP request/response, DNS/IP/port/TCP/TLS ở mức đọc lỗi kết nối, ASGI server/app và middleware.
- [ ] Depends/sub-dependencies và cache theo request theo cơ chế thực tế.
- [ ] Lifespan, dependency có yield và cleanup khi thành công/lỗi.
- [ ] def/async def, blocking I/O, concurrency khác CPU parallelism.
**Lesson:** L01 — HTTP/ASGI và sync/async; L02 — dependency/request resources; L03 — lifespan và cleanup.
**Đầu ra:** app tối thiểu và tài nguyên fake có thể trace start/request/cleanup.
**Để sau:** viết ASGI server/container DI riêng. **Nguồn:** [FastAPI tutorial](https://fastapi.tiangolo.com/tutorial/), [async](https://fastapi.tiangolo.com/async/).

## M1-2 · Router–Service–Repository và REST CRUD
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M1-2-fastapi-rest` · **Tiên quyết:** M1-1.
**Mục tiêu:** tách HTTP, nghiệp vụ và lưu trữ cho một feature nhỏ.
- [ ] Path/query/body, methods và status codes.
- [ ] Pydantic request/response schemas khác domain/ORM model.
- [ ] Router gọi service, repository boundary khi có lợi.
- [ ] Filter/sort/pagination có contract và thứ tự ổn định.
**Lesson:** L01 — request/response và schemas; L02 — CRUD tài liệu qua các lớp; L03 — list và PageResponse.
**Đầu ra:** CRUD metadata tài liệu in-memory, response không lộ field nội bộ.
**Để sau:** GraphQL/gRPC, phân trang cursor nâng cao. **Nguồn:** [FastAPI tutorial](https://fastapi.tiangolo.com/tutorial/), [Pydantic models](https://docs.pydantic.dev/latest/concepts/models/).

## M1-3 · SQLAlchemy ORM, Session và transaction nhập môn
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M1-3-sqlalchemy` · **Tiên quyết:** M1-2; dạy SELECT/PK/FK tối thiểu trước ORM.
**Mục tiêu:** hiểu object, session và SQL thực thi thay vì chỉ gọi API ORM.
- [ ] Mapping/table/PK/FK, model khác schema Pydantic.
- [ ] select, relationship và CRUD qua session theo request.
- [ ] Unit of work, flush/commit/rollback và boundary tường minh.
- [ ] Loading/serialization trong phạm vi session, không chia session cho task đồng thời.
**Lesson:** L01 — mapping và session; L02 — queries/paging/relationships; L03 — transaction và kết quả SQL.
**Đầu ra:** CRUD có DB và rollback case; chọn sync trước, ghi rõ driver/phiên bản.
**Để sau:** ORM async trước khi hiểu session. **Nguồn:** [SQLAlchemy Session Basics](https://docs.sqlalchemy.org/en/20/orm/session_basics.html).

## M1-4 · Validation và error contract
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M1-4-validation-error` · **Tiên quyết:** M1-2; dùng M1-3 cho lỗi DB.
**Mục tiêu:** phân biệt input sai, business conflict và lỗi hệ thống.
- [ ] Pydantic validation/coercion/strictness đúng phiên bản.
- [ ] Request validation, HTTPException và exception handler.
- [ ] Business exception/code/message và status có nghĩa.
- [ ] Debug bằng minimal reproduction, traceback/cause, breakpoint/log và giả thuyết; không lộ stack trace/secret ra client, không giả server bug thành lỗi người dùng.
**Lesson:** L01 — binding/validation và lỗi mặc định; L02 — business/error response và logging; L03 — debug lỗi thật và giữ regression case.
**Đầu ra:** contract lỗi nhất quán, phân biệt input/biz/system; một bug có bước tái hiện, nguyên nhân và cách kiểm sau sửa.
**Để sau:** custom framework exception. **Nguồn:** [Pydantic models](https://docs.pydantic.dev/latest/concepts/models/), [FastAPI errors](https://fastapi.tiangolo.com/tutorial/handling-errors/).

## M1-5 · Config, env và secrets
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M1-5-config-env` · **Tiên quyết:** M1-1.
**Mục tiêu:** cùng code chạy được các môi trường mà không lộ credentials.
- [ ] pydantic-settings, env và validation cấu hình khi khởi động.
- [ ] Dev/test/prod tách DB và credential thực sự.
- [ ] Không hard-code secret; file mẫu không chứa secret thật.
- [ ] Precedence theo công cụ đã chọn, cache settings và override test.
**Lesson:** L01 — settings và nguồn giá trị; L02 — môi trường, secret và lỗi startup.
**Đầu ra:** cấu hình tái tạo được, thiếu config bắt buộc báo đúng chỗ.
**Để sau:** hệ thống secret phân tán tự xây. **Nguồn:** [Pydantic Settings](https://docs.pydantic.dev/latest/concepts/pydantic_settings/).

## M1-6 · Testing nền tảng
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M1-6-pytest-api` · **Tiên quyết:** M1-2 đến M1-5.
**Mục tiêu:** biết test đang chứng minh điều gì và cô lập tài nguyên.
- [ ] pytest assertions/fixtures/parametrize và test boundary.
- [ ] TestClient/HTTPX, dependency override và cleanup.
- [ ] Unit khác integration; DB test không phải DB người dùng.
- [ ] Mock upstream có giới hạn; lỗi/ownership ngoài happy path.
**Lesson:** L01 — test service và fixture; L02 — API/dependency/DB integration.
**Đầu ra:** test có ích cho validation, nghiệp vụ và rollback với tài nguyên cô lập.
**Để sau:** học mọi pytest plugin. **Nguồn:** [pytest fixtures](https://docs.pytest.org/en/stable/how-to/fixtures.html), [FastAPI testing](https://fastapi.tiangolo.com/tutorial/testing/).

## M2-1 · SQL và index
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M2-1-sql-index` · **Tiên quyết:** M1-3.
**Mục tiêu:** đọc kết quả/query plan và ghi dữ liệu đúng điều kiện.
- [ ] SELECT/WHERE/ORDER BY/NULL, JOIN và số dòng kết quả.
- [ ] GROUP BY/HAVING, subquery/EXISTS cơ bản.
- [ ] INSERT/UPDATE/DELETE an toàn, constraints và affected rows.
- [ ] Index, composite order, EXPLAIN/ANALYZE và chi phí write/storage.
**Lesson:** L01 — query/join với bảng mẫu; L02 — tổng hợp và ghi an toàn; L03 — index và đo trước/sau.
**Đầu ra:** queries cho list tài liệu/jobs và phép đo query minh bạch.
**Để sau:** stored procedure/DBA chuyên sâu. **Nguồn:** [PostgreSQL tutorial](https://www.postgresql.org/docs/current/tutorial.html).

## M2-2 · PostgreSQL thực chiến
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M2-2-postgres` · **Tiên quyết:** M2-1.
**Mục tiêu:** giữ dữ liệu đúng khi có lỗi và các request đồng thời.
- [ ] Types, identity/sequence và constraints.
- [ ] Parameter binding chống SQL injection.
- [ ] MVCC/isolation, lost update và khóa/atomic update theo case.
- [ ] Transaction boundary, deadlock/retry có điều kiện và vacuum nhận diện; dump/restore, kiểm dữ liệu phục hồi ở DB thử riêng.
**Lesson:** L01 — types/constraints và query params; L02 — transaction/MVCC; L03 — tranh chấp dữ liệu và phục hồi dữ liệu cơ bản.
**Đầu ra:** kiểm một case hai request cập nhật cùng quota/job; backup rồi restore vào DB thử trống và kiểm nội dung. Không cần AWS/RDS mới học phục hồi.
**Để sau:** replication/tuning DBA sâu. **Nguồn:** [PostgreSQL concurrency](https://www.postgresql.org/docs/current/mvcc.html), [SQL dump/restore](https://www.postgresql.org/docs/current/backup-dump.html).

## M2-3 · Alembic migrations
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M2-3-alembic` · **Tiên quyết:** M1-3, M2-2.
**Mục tiêu:** nâng schema có lịch sử và kế hoạch bảo toàn dữ liệu.
- [ ] revision/down_revision, version table và graph/heads.
- [ ] Autogenerate là bản nháp cần review, không tự biết mọi rename/data change.
- [ ] Upgrade DB mới/cũ, seed/reference data và môi trường riêng.
- [ ] Expand/backfill/constraint; giới hạn downgrade và backup/restore.
**Lesson:** L01 — revision và upgrade; L02 — autogenerate/seed; L03 — thay đổi có dữ liệu và release.
**Đầu ra:** migrations dựng DB mới và nâng DB cũ, không dùng create_all thay migration production.
**Để sau:** viết migration engine riêng. **Nguồn:** [Alembic tutorial](https://alembic.sqlalchemy.org/en/latest/tutorial.html), [autogenerate](https://alembic.sqlalchemy.org/en/latest/autogenerate.html).

## M2-4 · ORM performance và connection pool
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M2-4-orm-performance` · **Tiên quyết:** M1-3, M2-1/2.
**Mục tiêu:** đo SQL/session/pool thay vì tăng timeout mù quáng.
- [ ] N+1, lazy/selectinload/joinedload và SQL count.
- [ ] Pagination/count và nhân dòng khi join collection.
- [ ] Session/connection lifetime, pool size/timeout theo worker/process.
- [ ] DB sync/async đúng driver; session riêng cho request/task.
**Lesson:** L01 — loading và N+1; L02 — pool/lifetime và đo bottleneck.
**Đầu ra:** so sánh SQL trước/sau một endpoint, giải thích giới hạn pool.
**Để sau:** benchmark giả không có dữ liệu đại diện. **Nguồn:** [SQLAlchemy relationship loading](https://docs.sqlalchemy.org/en/20/orm/queryguide/relationships.html), [pooling](https://docs.sqlalchemy.org/en/20/core/pooling.html).

## M3-1 · REST và hợp đồng API
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M3-1-rest-contract` · **Tiên quyết:** M1 C.
**Mục tiêu:** API dùng được bởi frontend/client và thay đổi có kiểm soát.
- [ ] Resource/method/status, errors và không nhét mọi lỗi vào 200.
- [ ] Filter/sort/page/cursor nhận diện, tổng số và thứ tự ổn định.
- [ ] Idempotency, retry và duplicate create.
- [ ] Compatibility/versioning, request/response schemas.
**Lesson:** L01 — contract thành công/lỗi; L02 — list/paging; L03 — idempotency/versioning.
**Đầu ra:** contract tài liệu/job nhất quán và edge cases có kiểm chứng.
**Để sau:** API gateway tùy biến. **Nguồn:** [FastAPI response model](https://fastapi.tiangolo.com/tutorial/response-model/).

## M3-2 · Security core cho API Python
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M3-2-api-security` · **Tiên quyết:** M1 C, M3-1.
**Mục tiêu:** bảo vệ danh tính và tài nguyên người dùng.
- [ ] Authentication/authorization và security dependencies.
- [ ] Password hashing theo khuyến nghị/stack thực tế, không plaintext.
- [ ] Ownership/tenant boundary, không tin userId client tự khai.
- [ ] CORS/CSRF theo credential; 401/403, rate/concurrency limits và logging; file upload/download có giới hạn dung lượng/loại, đường dẫn/key do server kiểm soát và quyền truy cập.
**Lesson:** L01 — danh tính/quyền và dependency; L02 — password/ownership, credential đang dùng và policy thu hồi/khôi phục tài khoản khi áp dụng; L03 — cookie/Bearer/CORS/CSRF và ranh giới file/resource.
**Đầu ra:** chặn truy cập chéo user; khi có file thật, local storage adapter trước cũng được nhưng không cho path traversal/public file tùy ý. Chọn một cách auth chạy thật; không bắt tự xây đủ password login lẫn provider login để đạt mức tối thiểu.
**Để sau:** ACL engine tự xây. **Nguồn:** [FastAPI Security](https://fastapi.tiangolo.com/tutorial/security/), [OWASP File Upload](https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html).

## M3-3 · JWT, refresh và phân quyền
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M3-3-jwt` · **Tiên quyết:** M3-2.
**Mục tiêu:** hiểu token nào được tin và logout/refresh tác động gì.
- [ ] Decode khác verify, issuer/audience/time/algorithm/keys và token purpose.
- [ ] Access/refresh, rotation/replay và thu hồi có đánh đổi.
- [ ] Claims → principal/permissions, role không thay ownership.
- [ ] Secret/key storage, HTTPS, token delivery và storage threat model.
**Lesson:** L01 — claims/validation và Bearer; L02 — refresh/logout; L03 — quyền và cases âm.
**Đầu ra:** với thiết kế dùng JWT, kiểm token sai/hết hạn/thiếu quyền và policy logout rõ. Sản phẩm dùng session/provider-managed auth phải giải thích khác biệt và kiểm phiên/quyền tương đương; không tự ghi đã triển khai JWT/refresh nếu không dùng.
**Để sau:** tự viết crypto. **Nguồn:** [FastAPI JWT tutorial](https://fastapi.tiangolo.com/tutorial/security/oauth2-jwt/), [JWT BCP](https://www.rfc-editor.org/rfc/rfc8725.html).

## M3-4 · OAuth2/OIDC và provider login
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M3-4-oauth2-oidc` · **Tiên quyết:** M3-2/3.
**Mục tiêu:** đăng nhập provider đúng giao thức, giữ quyền local riêng.
- [ ] Roles, public/confidential client, scope khác local role.
- [ ] Authorization code/PKCE/state/nonce theo flow và ID/access/refresh token.
- [ ] Issuer/audience/signature/time và provider discovery tin cậy.
- [ ] `(issuer, sub)` mapping, linking an toàn, local logout khác provider logout.
**Lesson:** L01 — OAuth2/OIDC và code flow; L02 — integration Python library/config; L03 — account mapping/quyền/logout.
**Đầu ra:** phân tích đúng provider flow/mapping/token; nếu sản phẩm chọn provider login thì phải kiểm tích hợp và case bị từ chối. Nếu đã chọn auth khác, có thể xác nhận kiến thức module nhưng ghi provider integration không áp dụng theo thiết kế, không tuyên bố đã chạy Google Login.
**Để sau:** tự host Authorization Server. **Nguồn:** [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html), [OAuth security BCP](https://www.rfc-editor.org/rfc/rfc9700.html).

## M3-5 · OpenAPI, HTTP client và model-provider boundary
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M3-5-openapi-http-client` · **Tiên quyết:** M1 C, M3-1; quyền thật dùng M3-2/3.
**Mục tiêu:** gọi dịch vụ ngoài có timeout, lỗi và contract kiểm được.
- [ ] OpenAPI/schema/docs và không xuất field nội bộ.
- [ ] HTTPX sync/async client lifetime, timeout/cancellation; URL/redirect/response size có ranh giới, chặn SSRF khi feature nhận URL không tin cậy.
- [ ] Retry có điều kiện, backoff/idempotency và phân biệt lỗi upstream.
- [ ] Provider adapter giả/thật, structured output validation và hạn mức input/output.
**Lesson:** L01 — OpenAPI và API client; L02 — timeout/retry/lỗi; L03 — adapter provider AI và contract.
**Đầu ra:** gọi provider giả với timeout/malformed output; API không nhận output model như dữ liệu luôn đúng.
**Để sau:** framework agent/RAG trước khi cần. **Nguồn:** [HTTPX timeouts](https://www.python-httpx.org/advanced/timeouts/), [FastAPI OpenAPI](https://fastapi.tiangolo.com/tutorial/metadata/), [OWASP SSRF](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html).

## M4-1 · Docker và Compose
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M4-1-docker` · **Tiên quyết:** M0-5, M1/M2 C.
**Mục tiêu:** dựng app/DB có môi trường tái tạo và dữ liệu được quản lý.
- [ ] Image/container/layer và dependency reproducibility.
- [ ] Non-root, env/secrets, build context và không nhúng credential.
- [ ] Network/volume, service DNS và DB readiness.
- [ ] Health/startup, migration step và shutdown/cleanup.
**Lesson:** L01 — image Python API; L02 — Compose app/DB và migration.
**Đầu ra:** chạy app/DB từ hướng dẫn rõ, bảo toàn dữ liệu qua restart theo thiết kế.
**Để sau:** Kubernetes trước nhu cầu. **Nguồn:** [Docker Learn](https://docs.docker.com/learn/).

## M4-2 · GitHub Actions CI
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M4-2-ci` · **Tiên quyết:** M0-5, M1-6, M4-1.
**Mục tiêu:** thay đổi qua kiểm tra, đóng gói và biết cách release cơ bản mà không bắt học AWS.
- [ ] Workflow/event/job/steps và permissions tối thiểu.
- [ ] Cài từ workflow dependency/lock, lint/type/test theo scope; dependency/advisory check có chính sách xử lý, không coi scan xanh là chứng nhận an toàn.
- [ ] DB service/migrations và secrets không lộ log.
- [ ] Build image/artifact có version; CI khác CD; HTTPS/proxy, process/restart/config, graceful shutdown và verify sau release; rollback code không tự hoàn tác schema/data.
**Lesson:** L01 — pipeline check; L02 — DB integration và build artifact; L03 — deployment/release cơ bản trên môi trường đã chọn, không phụ thuộc AWS.
**Đầu ra:** PR lỗi bị chặn, pipeline có bằng chứng; quy trình release/migration/verify/rollback. Môi trường local tái tạo được dùng để học trước, public deploy chỉ ghi đã làm khi có bằng chứng và người học cho phép.
**Để sau:** pipeline platform tự xây. **Nguồn:** [GitHub Actions](https://docs.github.com/en/actions), [FastAPI deployment](https://fastapi.tiangolo.com/deployment/).

## M4-3 · TDD và coverage có ý nghĩa
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M4-3-tdd-coverage` · **Tiên quyết:** M1-6, feature đang có.
**Mục tiêu:** test rủi ro thực, không làm coverage để trang trí.
- [ ] Nhận diện red/green/refactor và chọn boundary; không bắt mọi thay đổi đều theo test-first để được công nhận.
- [ ] Test quyền, duplicate/retry, failure/rollback và upstream contract.
- [ ] Coverage không chứng minh assertions đúng; tránh test mirror implementation.
- [ ] Fake/mocks vs integration và giới hạn mỗi loại.
**Lesson:** L01 — một feature theo TDD; L02 — coverage/risk và regression.
**Đầu ra:** một regression được tái hiện bằng test rồi sửa, không yêu cầu % vô căn cứ.
**Để sau:** property-based testing sâu. **Nguồn:** [pytest](https://docs.pytest.org/en/stable/getting-started.html), [coverage.py](https://coverage.readthedocs.io/).

## M4-4 · Logging và kiến trúc thay được
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M4-4-logging-boundaries` · **Tiên quyết:** M0-2, M1 C, M3-5.
**Mục tiêu:** trace lỗi và thay adapter mà không dựng kiến trúc thừa.
- [ ] Structured logs, correlation/request/job ID.
- [ ] Không log token, prompt/dữ liệu cá nhân nguyên bản thiếu chính sách.
- [ ] Router/service/provider/storage boundary và composition root.
- [ ] Ports/adapters tối thiểu; refactor theo nhu cầu, không thêm interface mọi class.
**Lesson:** L01 — logging từ request tới job; L02 — adapter boundary và refactor nhỏ.
**Đầu ra:** theo được một lỗi thật bằng ID, thay fake provider không phá API.
**Để sau:** hexagonal framework tự xây. **Nguồn:** [Python logging](https://docs.python.org/3/library/logging.html), [OpenTelemetry Python](https://opentelemetry.io/docs/languages/python/).

## M5-1 · Redis và cache
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M5-1-redis` · **Tiên quyết:** M2 C, M3-2, M4-1.
**Mục tiêu:** giảm chi phí/độ trễ mà không làm lẫn quyền và tính nhất quán.
- [ ] Cache-aside, TTL, invalidation và stale data.
- [ ] Cache key có user/tenant/model/prompt version theo feature.
- [ ] Stampede, lỗi Redis và fallback có giới hạn.
- [ ] Không cache secret hoặc coi Redis tự là source of truth.
**Lesson:** L01 — cache và key design; L02 — invalidation/failure/cost.
**Đầu ra:** đo cache có lợi và chứng minh không trả dữ liệu chéo user.
**Để sau:** distributed lock tổng quát. **Nguồn:** [Redis develop](https://redis.io/docs/latest/develop/).

## M5-2 · Background jobs, queue và event-driven
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M5-2-jobs-events` · **Tiên quyết:** M2/M3/M4 C.
**Mục tiêu:** tác vụ AI lâu không giữ request vô hạn, trạng thái phục hồi được.
- [ ] BackgroundTasks in-process khác queue/worker bền vững.
- [ ] Job lifecycle, poll/result, owner, timeout/cancel; admission/concurrency limits và ngữ nghĩa hủy/cost khi tác vụ đang chạy.
- [ ] Delivery/retry/idempotency, duplicate và consistency DB/enqueue.
- [ ] Chọn một queue thực dụng (ví dụ Celery) khi cần; Kafka chỉ nhận diện khi nhu cầu stream/event log phù hợp.
**Lesson:** L01 — job API/lifecycle; L02 — worker/retry/durability; L03 — enqueue/DB boundary và lỗi đồng thời.
**Đầu ra:** nếu xử lý lâu/durability được yêu cầu, job có trạng thái/quyền, kiểm restart/duplicate và worker sở hữu tài nguyên riêng. Nếu sản phẩm chỉ xử lý đồng bộ ngắn, phải chứng minh timeout/input/concurrency hữu hạn và mô tả đúng hành vi khi mất kết nối/restart; không bắt dựng queue nhưng cũng không được hứa job bền vững. Cách không dùng queue vẫn phải hiểu và phân tích các failure case trong lesson.
**Để sau:** Kafka cluster và exactly-once khẩu hiệu. **Nguồn:** [FastAPI BackgroundTasks](https://fastapi.tiangolo.com/tutorial/background-tasks/), [Celery introduction](https://docs.celeryq.dev/en/stable/getting-started/introduction.html).

## M5-3 · Modular monolith và microservices
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M5-3-service-boundaries` · **Tiên quyết:** M4 C, M5-2.
**Mục tiêu:** chọn ranh giới triển khai theo vấn đề có thật.
- [ ] Module boundary vs process/service boundary.
- [ ] Distributed failure/timeout, ownership dữ liệu và consistency.
- [ ] Giao tiếp sync/event và operation overhead.
- [ ] Khi nào giữ monolith, tách worker/model service khi nào có lợi.
**Lesson:** L01 — boundaries và trade-off; L02 — tách một thành phần có lý do.
**Đầu ra:** quyết định kiến trúc có bằng chứng; không bắt tách service chỉ để hoàn thành bài.
**Để sau:** service mesh. **Nguồn:** [AWS microservices guidance](https://docs.aws.amazon.com/whitepapers/latest/microservices-on-aws/microservices-on-aws.html).

## M5-4 · Health, readiness và metrics
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M5-4-health-metrics` · **Tiên quyết:** M4 C, M5-2.
**Mục tiêu:** biết hệ thống sống, sẵn sàng và đang chậm/hỏng ở đâu.
- [ ] Liveness/readiness/startup và check dependency có budget.
- [ ] Latency/error/traffic, queue age/depth và DB pool pressure.
- [ ] Traces/request/job IDs; labels/cardinality và tránh PII.
- [ ] Model latency/cost/error metrics, không chỉ token count.
**Lesson:** L01 — health/readiness; L02 — metrics/traces và cảnh báo có hành động.
**Đầu ra:** endpoint/metrics đủ để phân biệt app sống nhưng không phục vụ được.
**Để sau:** tự viết Actuator bản Python. **Nguồn:** [OpenTelemetry Python](https://opentelemetry.io/docs/languages/python/).

## M5-5 · System Design cho sản phẩm AI
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M5-5-ai-product-design` · **Tiên quyết:** M2–M4 C, M5-2/4.
**Mục tiêu:** chọn giải pháp theo tải, chi phí, quyền và failure mode.
- [ ] Requirements/SLO, capacity và latency budget.
- [ ] DB/storage/cache/queue, tenant isolation và backpressure.
- [ ] Provider timeout/quota/cost, quota bị vượt và request đồng thời, idempotency và degraded behavior; state model/document lifecycle, timestamps UTC và xóa/retention theo policy.
- [ ] Model/tool output là untrusted; eval dataset/version/provenance và quyền retrieval khi feature có RAG.
**Lesson:** L01 — yêu cầu/ước lượng/boundary; L02 — dataflow và failure; L03 — AI-specific cost/safety/evaluation trade-off.
**Đầu ra:** thiết kế sản phẩm có assumptions, bottleneck và phép kiểm chứng; mock provider dùng được.
**Để sau:** multi-region khi chưa có lý do. **Nguồn:** [FastAPI async/ML](https://fastapi.tiangolo.com/async/), [OWASP GenAI risks](https://genai.owasp.org/llm-top-10/).

## M6A-1 · Clean Code Python và refactoring
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M6A-1-clean-code` · **Tiên quyết:** feature/test đã có từ M1/M4.
**Mục tiêu:** đọc/sửa code dễ hơn mà không đổi behavior vô tình.
- [ ] Naming, hàm nhỏ có ý nghĩa, types và lỗi rõ.
- [ ] Cohesion/coupling, tránh abstraction sớm và Java-style boilerplate.
- [ ] Refactor từng bước có regression tests.
- [ ] Ruff/formatter/type checker theo vai trò; tool xanh không tự chứng minh logic đúng.
**Lesson:** L01 — đọc code và chọn vấn đề; L02 — refactor feature có bằng chứng.
**Đầu ra:** diff nhỏ dễ review, behavior quan trọng được giữ.
**Để sau:** viết lại toàn app chỉ để đổi folder. **Nguồn:** [Ruff](https://docs.astral.sh/ruff/), [Python style guide](https://peps.python.org/pep-0008/).

## M6A-2 · Creational và structural patterns theo Python
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6A-2-patterns-cs` · **Tiên quyết:** M0-2, M6A-1.
**Mục tiêu:** nhận diện vấn đề pattern giải quyết, chọn cách đơn giản trước.
- [ ] Factory/Builder có điều kiện; function/dataclass khi đủ.
- [ ] Adapter/Facade cho provider/storage.
- [ ] Decorator/wrapper khác framework magic.
- [ ] Giới hạn/testability và chi phí abstraction.
**Lesson:** L01 — tạo object/config; L02 — bọc/thay provider.
**Đầu ra:** so sánh hai cách và áp một pattern khi code thật cần.
**Để sau:** catalogue mọi pattern bằng lớp rỗng. **Nguồn:** [Python dataclasses](https://docs.python.org/3/library/dataclasses.html).

## M6A-3 · Behavioral patterns theo Python
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6A-3-patterns-behavioral` · **Tiên quyết:** M0-2, M5-2.
**Mục tiêu:** thay đổi hành vi và workflow mà vẫn hiểu được luồng.
- [ ] Strategy bằng callable/protocol khi phù hợp.
- [ ] Command và tách ý định khỏi thực thi.
- [ ] Observer/event, ordering và lỗi consumer.
- [ ] Template method vs composition, không lạm dụng inheritance.
**Lesson:** L01 — strategy/command; L02 — events và composition.
**Đầu ra:** thay policy/provider/workflow nhỏ có test, không tạo pattern để đủ tên.
**Để sau:** workflow engine tổng quát. **Nguồn:** [Python callable/type protocols](https://docs.python.org/3/library/typing.html).

## M6A-4 · DDD Lite, Hexagonal và C4
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6A-4-domain-architecture` · **Tiên quyết:** M0-2, M4-4, M5-5.
**Mục tiêu:** diễn đạt domain/boundary và mô hình triển khai nhất quán.
- [ ] Entity/value object và invariants theo domain có thật.
- [ ] Application/domain/infrastructure và transaction boundary.
- [ ] Ports/adapters không bắt tạo interface mọi dependency.
- [ ] Context/container/component diagrams và ngôn ngữ nhất quán.
**Lesson:** L01 — domain và boundary; L02 — sơ đồ C4/diff kiến trúc.
**Đầu ra:** sơ đồ giải thích được code/deployment hiện tại và giới hạn.
**Để sau:** tactical DDD đầy đủ. **Nguồn:** [C4 model](https://c4model.com/).

## M6B-1 · AWS Core và chi phí
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6B-1-aws-core` · **Tiên quyết:** M4-1, M3-2; chỉ lab khi người học cho phép.
**Mục tiêu:** hiểu identity/network/resource và tránh bật dịch vụ vô kiểm soát.
- [ ] IAM/least privilege và không dùng root credential trong app.
- [ ] VPC/subnet/security group, public/private boundary.
- [ ] Compute/storage và shared responsibility.
- [ ] Budget/ước tính/cleanup; không giả định free tier/credit của người gửi.
**Lesson:** L01 — IAM/network; L02 — resource/cost và kế hoạch lab.
**Đầu ra:** thiết kế quyền/mạng/chi phí trước khi tạo resource.
**Để sau:** tự động tạo cloud chỉ vì có bài học. **Nguồn:** [AWS IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction.html).

## M6B-2 · RDS, S3 và Python SDK
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6B-2-rds-s3` · **Tiên quyết:** M6B-1, M2 C.
**Mục tiêu:** lưu metadata/file đúng quyền và có kế hoạch phục hồi.
- [ ] RDS PostgreSQL/network/credential và connection budget.
- [ ] S3 object/key/bucket policy, không mở public mặc định.
- [ ] Presigned URL ngắn hạn, ownership và giới hạn upload/download.
- [ ] Backup/restore, retention và xóa theo chính sách.
**Lesson:** L01 — DB managed; L02 — file storage/presigned URL.
**Đầu ra:** lab được cho phép hoặc bản thiết kế/mock với ghi rõ chưa chạy cloud.
**Để sau:** lưu file nhạy cảm vào bucket công khai. **Nguồn:** [Boto3](https://docs.aws.amazon.com/boto3/latest/), [S3 presigned URLs](https://docs.aws.amazon.com/AmazonS3/latest/userguide/using-presigned-url.html).

## M6B-3 · Deploy Python API lên AWS
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6B-3-deploy-aws` · **Tiên quyết:** M6B-1/2, M4 C, M5-4.
**Mục tiêu:** release một phiên bản có HTTPS, health và đường rollback phù hợp schema.
- [ ] Chọn compute/container theo nhu cầu, không học mọi dịch vụ cùng lúc.
- [ ] Image/config/secrets/network và permissions tối thiểu.
- [ ] Migration như release step, rollback app không tự rollback data.
- [ ] HTTPS/domain/health và worker deployment.
**Lesson:** L01 — deployment plan và artifact; L02 — release/verify/rollback.
**Đầu ra:** deploy có bằng chứng nếu được phép, hoặc chưa xác minh nếu chỉ thiết kế.
**Để sau:** multi-region. **Nguồn:** [FastAPI deployment](https://fastapi.tiangolo.com/deployment/), [AWS ECS guide](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/Welcome.html).

## M6B-4 · AWS operations và cleanup
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M6B-4-aws-ops` · **Tiên quyết:** M6B-3.
**Mục tiêu:** phát hiện sự cố/chi phí và khôi phục có quy trình.
- [ ] Logs/metrics/alarms và trace hành động quan trọng.
- [ ] Credential rotation/quyền và dữ liệu nhạy cảm.
- [ ] Billing/retention/cost anomaly và giới hạn tài nguyên.
- [ ] Backup restore drill, incident note và cleanup resource thật.
**Lesson:** L01 — vận hành/cảnh báo; L02 — phục hồi và kết thúc lab.
**Đầu ra:** runbook/cleanup có xác minh, không nói đã xóa khi mới liệt kê lệnh.
**Để sau:** SRE platform sâu. **Nguồn:** [CloudWatch](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/WhatIsCloudWatch.html).

## M7-1 · DSA interview theo pattern
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M7-1-dsa-interview` · **Tiên quyết:** M0-3/4.
**Mục tiêu:** giải thích cách nghĩ và kiểm edge case nếu có nhu cầu phỏng vấn.
- [ ] Hash/two pointers/window.
- [ ] Traversal/heap và chọn pattern.
- [ ] Complexity và correctness reasoning.
- [ ] Tự kiểm ví dụ/counterexample, không học thuộc đáp án.
**Lesson:** L01 — pattern dữ liệu tuyến tính; L02 — graph/heap và trình bày.
**Đầu ra:** bài giải có lý do/complexity/kiểm chứng.
**Để sau:** luyện số lượng bài không mục tiêu. **Nguồn:** [Python collections](https://docs.python.org/3/library/collections.html).

## M7-2 · System Design interview
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M7-2-design-interview` · **Tiên quyết:** M5-5.
**Mục tiêu:** trình bày thiết kế theo yêu cầu, không kể tên dịch vụ.
- [ ] Clarify requirements và SLO.
- [ ] Estimate/capacity và data/API model.
- [ ] Bottleneck/failure và consistency trade-off.
- [ ] Giải thích thay đổi thiết kế khi assumption đổi.
**Lesson:** L01 — bài thiết kế có dữ kiện; L02 — phản biện và đánh đổi.
**Đầu ra:** bản thiết kế và câu trả lời có giả định rõ.
**Để sau:** học thuộc sơ đồ big-tech. **Nguồn:** [AWS Well-Architected](https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html).

## M7-3 · Behavioral STAR
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** E
**Topic:** `M7-3-behavioral-star` · **Tiên quyết:** có trải nghiệm học/project thật; không cần kinh nghiệm đi làm.
**Mục tiêu:** kể chính xác vai trò, quyết định và kết quả.
- [ ] Situation/task/action/result từ việc có thật.
- [ ] Phân biệt đóng góp cá nhân và nhóm.
- [ ] Nêu thất bại/đánh đổi/bài học, không bịa số liệu.
- [ ] Liên hệ bằng chứng commit/test/issue khi có.
**Lesson:** L01 — dựng câu chuyện; L02 — phản hồi và chỉnh diễn đạt.
**Đầu ra:** bộ chuyện trung thực; chưa có kinh nghiệm thì nói chưa có.
**Để sau:** viết sẵn thành tích giả. **Nguồn:** project log/snapshot thật của người học; hướng dẫn phỏng vấn của đơn vị ứng tuyển khi đã xác định.

## M7-4 · Portfolio và bàn giao sản phẩm
**Trạng thái:** 🔵 Chưa bắt đầu · **Tuyến:** C
**Topic:** `M7-4-portfolio-handoff` · **Tiên quyết:** các module C trước đó; E theo feature tự chọn.
**Mục tiêu:** biến các feature tích lũy thành sản phẩm có thể giới thiệu, chạy và tiếp tục phát triển.
- [ ] README/setup/env/API examples và dữ liệu mẫu không chứa PII/secret.
- [ ] Evidence: test/migration/API/job/deploy thực có, nói rõ giới hạn/mock.
- [ ] Runbook, chi phí/quyền dữ liệu, failure/cleanup và kế hoạch release; nghiệm thu chuẩn tối thiểu trong 09 bằng bằng chứng, không chỉ dựa điểm bài viết.
- [ ] Tổng kết kiến thức đã học/còn thiếu, bước phát triển AI Engineering tiếp theo.
**Lesson:** L01 — ghép feature/contract và demo; L02 — nghiệm thu/runbook/bàn giao; **L03 — Tổng kết hành trình và bước phát triển tiếp theo (lesson cuối)**.
**Đầu ra:** bản release/demo cùng bằng chứng thật; không bịa đã deploy hoặc hoàn tất E. Đây là sản phẩm xuyên suốt, không tạo capstone mới ở cuối khóa.
**Để sau:** mở thêm toàn bộ khóa mới trong bài tổng kết. **Nguồn:** [GitHub README](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes), [FastAPI deployment](https://fastapi.tiangolo.com/deployment/).

**Hợp đồng lesson cuối:** khi Agent sinh M7-4/L03, dùng [08_PROMPT_LESSON_CUOI.md](08_PROMPT_LESSON_CUOI.md). File `Notes/M7-4/LESSON_03_TONG_KET_HANH_TRINH.md` phải kết thúc bằng: **Chúc bạn Nguyên, Ban, Hùng, Tô Dân, chị Tâm hoàn thành khoá và học tốt ạ!** Đây là yêu cầu cho bài sẽ sinh sau, không phải bài cuối đã được tạo.

## Tài liệu và phạm vi duy trì

Nguồn trong roadmap là điểm xuất phát chính thức theo chủ đề; phải đọc trang cụ thể, kiểm phiên bản và bổ sung nguồn/video cho từng lesson khi sinh. Không có URL cố định nào được bảo đảm không đổi. Outline không sao chép nội dung khóa học Java, không dịch các bài/đề cũ, không đồng bộ với Vault cá nhân của người biên soạn.

Chỉnh cấu trúc khóa sau này phải giữ ID/topic giữa 01, 02, 05 và hợp đồng lesson cuối nhất quán. Chưa có đầu vào người nhận thì không tự đánh dấu module đã qua hoặc bỏ các nguyên tắc quan trọng để “rush”.
