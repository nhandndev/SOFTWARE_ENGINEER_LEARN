# Học Software Engineering để đưa AI thành sản phẩm · Python → FastAPI

> Bộ khung học độc lập dành cho người đang học AI/ML, muốn xây API và vận hành sản phẩm. Chỉ có roadmap, context, prompt, template và tiến độ trống; bài học chi tiết sẽ được Agent sinh khi người học yêu cầu.

## Hướng dẫn sử dụng — đọc phần này trước

1. Copy **nguyên thư mục này** sang máy/thư mục riêng của bạn; mỗi người dùng một bản để không ghi đè tiến độ nhau.
2. Mở chính thư mục đó làm workspace của Agent. Gửi prompt khởi động bên dưới.
3. Bắt đầu M0-1; nếu đã vững Python, đề nghị kiểm tra đầu vào đúng phạm vi để xác định phần có thể đi nhanh. Không tự nhận đã hoàn thành chỉ vì từng học notebook.

```text
Đọc AGENTS.md, AI_CONTEXT.md, 09_CHUAN_DAU_RA_SE_TOI_THIEU.md,
05_TIEN_DO.md và mục lục 01_LO_TRINH.md
trong workspace này. Tôi đang học AI và muốn học SE để làm sản phẩm
bằng Python/FastAPI. Dùng 07_PROMPT_TAO_BAI_HOC.md tạo lesson đầu tiên
của module cốt lõi chưa học. Chỉ tạo một lesson kèm đề và đáp án/rubric.
Nếu tôi yêu cầu chỉ lý thuyết, không tạo đề. Không đọc repo Java bên ngoài,
không mang điểm hay hồ sơ của người khác sang, không sinh cả khóa một lần.
```

### Cách học khuyến nghị: Agent quản lý file, LLM trò chuyện để hiểu bài

**Sau khi Agent tạo bài, nên copy nội dung file Markdown bài học sang LLM trò chuyện để học và hỏi kỹ hơn**, thay vì dùng Agent cho mọi câu hỏi. Cách này tách việc quản lý tài liệu khỏi buổi trao đổi: bạn có thể hỏi lại nhiều lần, xin ví dụ nhỏ, giải thích từng dòng hoặc diễn giải bằng lời của mình. Chất lượng giải thích vẫn cần kiểm theo ví dụ và nguồn, không tự coi LLM là luôn đúng.

| Công việc | Dùng công cụ nào? |
|---|---|
| Tạo bài/đề theo roadmap; đọc/sửa file; lưu ghi chú, snapshot và tiến độ | Agent trong folder học của bạn |
| Giải thích chậm, hỏi đáp, ví dụ khác, phân tích code/luồng hoặc kiểm cách hiểu | LLM trò chuyện với bài Markdown bạn cung cấp |
| Chấm chính thức, giữ lịch sử và xác nhận phần thực hành | Mang bài làm/bằng chứng về Agent để xử lý theo 03 và 09 |

Không bắt buộc dùng hai công cụ; Agent vẫn có thể giảng bài. Đây là workflow được khuyến nghị để bạn tập trung hiểu bài mà vẫn giữ hồ sơ học nhất quán.

### Một vòng học cụ thể

1. **Nhờ Agent tạo một lesson:** dùng prompt bắt đầu ở trên hoặc nói rõ module/lesson. Nhận đường dẫn file bài trong `Notes/`, đề và đáp án riêng nếu có.
2. **Mở và copy bài học:** copy **nội dung** file `.md`, không chỉ gửi đường dẫn trên máy. Nếu bài dài, gửi mục lục/ngữ cảnh chung và từng phần cần học. Chưa mở `__DAPAN.md` nếu đang muốn tự làm đề.
3. **Dán vào LLM để học:** dùng prompt mẫu bên dưới, hỏi tiếp đúng phần chưa hiểu. Gửi code/schema/dữ liệu liên quan khi câu hỏi phụ thuộc chúng.
4. **Tự diễn giải hoặc làm thử:** nói lại luồng bằng lời, thử input khác, đọc/chữa một đoạn code hoặc làm feature theo nhu cầu. Nếu làm bài kiểm tra, điền vào file đề rồi **lưu file trước khi nhờ chấm**.
5. **Mang kết quả về Agent:** gửi bài làm đã lưu hoặc nội dung làm trong chat; Agent chấm từng câu, chữa bài và giữ snapshot. Nhận xét miệng từ LLM chưa tự trở thành điểm chính thức trong folder.
6. **Lưu điều đã hiểu thêm:** copy phần giải thích đáng giữ hoặc tự tóm tắt, yêu cầu Agent kiểm rồi bổ sung vào ghi chú đúng lesson. Muốn học tiếp, nhờ Agent đọc tiến độ và đề xuất lesson kế.

### Prompt dán vào LLM sau khi copy bài Markdown

```text
Tôi đang học SE/Backend bằng Python/FastAPI để xây sản phẩm AI.
Dưới đây là bài học Markdown của tôi. Hãy dùng bài này làm ngữ cảnh,
không giả định tôi đã biết các lesson khác hoặc có thể đọc file trên máy tôi.

Trước hết giải thích bức tranh chung ngắn gọn. Sau đó hướng dẫn từng
phần nhỏ, dùng ví dụ có input → các bước xử lý → output/lỗi cụ thể.
Nếu có sơ đồ hoặc code, giải thích ý nghĩa từng bước và vì sao cần nó.
Hỏi tôi muốn làm rõ phần nào trước khi giảng tiếp một đoạn dài.

Khi tôi nói lại cách hiểu, hãy chỉ rõ ý đúng, ý thiếu và ý sai.
Nếu mở rộng ngoài bài, ghi rõ đó là phần mới và nhắc tiên quyết cần có.
Đừng chỉ chép lại bài hoặc đưa lời giải đề thi khi tôi chưa yêu cầu.
Nếu thông tin thiếu hoặc phụ thuộc phiên bản/cấu hình, hãy nói rõ.

Nội dung bài học:
<Dán Markdown ở đây>
```

### Mang kiến thức từ LLM về folder

Chat bên LLM **không mặc nhiên cập nhật file hoặc tiến độ** của workspace. Bạn mang nội dung cần giữ về Agent, ví dụ:

```text
Tôi vừa học thêm qua LLM. Đây là phần giải thích/tóm tắt cần lưu:
<Dán nội dung>

Hãy đối chiếu với lesson <module/lesson hoặc đường dẫn file>,
kiểm tra tính đúng và ghi rõ phần bổ sung ngoài bài nếu có.
Bổ sung vào ghi chú của lesson, không sửa bài làm gốc hoặc tự đổi điểm.
```

Nếu chỉ dùng LLM trò chuyện, bạn có thể cung cấp các file liên quan và tự lưu Markdown kết quả về folder. Đừng giả định một đường dẫn local hoặc lịch sử chat khác đã được LLM đọc. Với chấm chính thức, cung cấp đề, câu trả lời và rubric đúng phiên bản để giữ được bằng chứng.

### Các câu dùng hằng ngày với Agent

| Bạn cần | Có thể nói |
|---|---|
| Lập buổi học | “Tôi có 60 phút hôm nay, đọc tiến độ rồi đề xuất việc phù hợp.” |
| Tạo bài kế | “Đọc 05 và 01, tạo lesson tiếp theo theo 07; một bài mỗi lượt.” |
| Chỉ muốn đọc lý thuyết | “Tạo bài học module … lesson …, chỉ lý thuyết, chưa cần đề.” |
| Làm bài | “Tạo đề lesson … theo 02, khó và mở rộng vấn đề, không giới hạn số câu cố định.” |
| Chấm bài | “Dùng 03 chấm file `Exams/de-kiem-tra/<tên-file-đã-làm>.md`, chữa từng câu và lưu snapshot.” |
| Ôn chỗ hổng | “Dựa trên snapshot mới nhất, giảng lại phần sai/thiếu và cho đề vá đúng nhóm đó.” |
| Muốn code | “Cho một feature/lab nhỏ trong aiproduct, có yêu cầu, setup và nghiệm thu để tôi tự viết.” |

## Các file điều khiển

| File | Dùng khi nào? |
|---|---|
| [AGENTS.md](AGENTS.md) | Agent đọc trước khi hành động; định tuyến yêu cầu và giới hạn ghi |
| [AI_CONTEXT.md](AI_CONTEXT.md) | Mục tiêu, nền người học, style dạy, stack và định hướng sản phẩm |
| [01_LO_TRINH.md](01_LO_TRINH.md) | 41 module outline; phân biệt cốt lõi và mở rộng |
| [02_PROMPT_TAO_DE.md](02_PROMPT_TAO_DE.md) | Tạo đề đúng lesson, có dữ kiện và rubric |
| [03_PROMPT_CHAM_DE.md](03_PROMPT_CHAM_DE.md) | Chấm theo ý nghĩa; chữa từng câu và lưu snapshot |
| [04_MAU_DE_KIEM_TRA.md](04_MAU_DE_KIEM_TRA.md) | Template đề/bài giải/nhận xét, chưa phải đề thật |
| [05_TIEN_DO.md](05_TIEN_DO.md) | Trạng thái, điểm, tài liệu đã có, thực hành và nhật ký |
| [06_PROMPT_HOM_NAY.md](06_PROMPT_HOM_NAY.md) | Lập buổi học vừa thời gian thực tế |
| [07_PROMPT_TAO_BAI_HOC.md](07_PROMPT_TAO_BAI_HOC.md) | Sinh từng lesson, đủ ví dụ/luồng/tài liệu và kiểm chất lượng |
| [08_PROMPT_LESSON_CUOI.md](08_PROMPT_LESSON_CUOI.md) | Hợp đồng cho lesson cuối, có lời chúc gửi nhóm bạn |
| [09_CHUAN_DAU_RA_SE_TOI_THIEU.md](09_CHUAN_DAU_RA_SE_TOI_THIEU.md) | Kết quả audit và 16 năng lực/bằng chứng tối thiểu để làm backend nhỏ |
| [ROADMAP_PROMPT.md](ROADMAP_PROMPT.md) | Tái tạo/cập nhật bộ khung này trong workspace khác |

## Học như thế nào?

Một lesson → đọc và diễn giải luồng → tình huống/feature nhỏ nếu cần → làm bài → Agent chấm, lưu snapshot → ôn đúng phần hổng → đi tiếp. Được tra cú pháp; cần hiểu dữ liệu, hợp đồng API, lỗi, bảo mật và đánh đổi.

**Bài kiểm tra mặc định khó và không giới hạn số câu cố định.** Agent chọn câu theo độ phủ, đào sâu nguyên nhân/failure modes, liên kết và mở rộng tình huống; không chỉ hỏi lại định nghĩa. Phần kiến thức mới ngoài bài có nhãn và điểm riêng. Quy tắc chi tiết ở 02, không quay về mặc định 8 câu/40đ.

Roadmap đầy đủ giữ 41 vị trí như hệ thống gốc, nhưng **27 module cốt lõi** tập trung làm sản phẩm và **14 module mở rộng** để học theo nhu cầu. Không bắt học hết DSA phỏng vấn, Kafka/microservices hoặc AWS trước khi có sản phẩm chạy. Phần mở rộng chưa học vẫn ghi chưa học.

Nền cốt lõi vẫn phải có lựa chọn cấu trúc/Big-O, terminal/network, yêu cầu/acceptance criteria, code review/debug, dependency maintenance, bảo vệ dữ liệu và backup/restore. “Mở rộng tự chọn” không có nghĩa được bỏ toàn bộ các nền này. Chỉ cần một phương án auth và execution model phù hợp sản phẩm; không ép triển khai đủ mọi lựa chọn công nghệ.

Capstone dự kiến là **`aiproduct`**: API quản lý tài liệu cá nhân và công việc xử lý AI, có user/quyền, DB, job trạng thái, kết quả và vận hành. Chưa tạo app trong bộ khung. Có thể dùng provider giả ở giai đoạn học, không bắt mua API model hay cloud.

## Cấu trúc để chia sẻ

```text
<workspace của người học>/
  AGENTS.md, AI_CONTEXT.md, README.md, ROADMAP_PROMPT.md
  01_LO_TRINH.md ... 09_CHUAN_DAU_RA_SE_TOI_THIEU.md
  Notes/                  # bài học được tạo sau
  Exams/de-kiem-tra/       # đề và đáp án riêng
  Exams/nhan-xet/          # snapshot nhận xét mỗi lần chấm
  Progress/               # nhật ký chi tiết khi có phát sinh
  aiproduct/              # chỉ tạo code khi người học yêu cầu thực hành
```

Tất cả đường dẫn trong bộ khung tính từ workspace này. Không cần repo gốc, thư mục Downloads hay Vault cá nhân của người biên soạn. Không tự đồng bộ sang Obsidian/ChatGPT của người khác; người nhận có thể mở thư mục học của mình thành Vault hoặc chọn cơ chế sync riêng.

## Điều chưa được giả định

Chưa có giờ học, điểm đầu vào, bài đã làm, project đã chạy hoặc tài khoản cloud của người nhận. Tên trong lời chúc không được dùng làm danh tính người học hay chia sẻ chung tiến độ. Các file `.gitkeep` chỉ giữ thư mục rỗng khi gửi qua Git.

Khởi tạo ngày 2026-11-24; đã đối chiếu hướng stack bằng nguồn Python, FastAPI, Pydantic, SQLAlchemy, Alembic và pytest chính thức. Link/version động phải kiểm lại khi sinh lesson; không pin “bản mới nhất” vào một phiên bản cố định trong roadmap.

## Nghiệm thu bộ khung ngày 2026-11-24

Đã kiểm ID/topic/phân tuyến của 41 module khớp bảng tiến độ, **13 file Markdown quản lý sau audit**, checklist chưa tick, điểm/ngày trống, link nội bộ và code fence. Đã rà riêng prompt sinh/chấm bài, scope người học mới, khác biệt Python với Java và hook lời chúc M7-4/L03. Notes/Exams/Progress chỉ có file giữ thư mục; chưa sinh lesson/đề/app. Nguồn official là nơi tra cứu theo chủ đề, không phải tuyên bố đã kiểm mọi dòng nội dung ở mọi URL hoặc đã chạy một app FastAPI.

Đọc [kết quả kiểm minimum SE](09_CHUAN_DAU_RA_SE_TOI_THIEU.md) để biết bản đầu thiếu/chưa rõ gì, đã vá ở đâu và điều kiện để kết luận có nền thực hành. Chuẩn này nhắm **backend nhỏ**, không tự bao quát kỹ năng frontend/mobile hoặc hệ thống có yêu cầu đặc thù.
