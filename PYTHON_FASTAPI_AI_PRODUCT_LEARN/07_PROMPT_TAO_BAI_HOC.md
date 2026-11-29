# Prompt sinh từng bài học

## Input

```text
module = <ID trong 01, ví dụ M1-2>
lesson = L01 | L02 | L03
che_do = BAI_HOC_KEM_DE | CHI_LY_THUYET
```

Mặc định BAI_HOC_KEM_DE. Người học yêu cầu không bài tập/chỉ đọc thì dùng CHI_LY_THUYET. Chưa biết module/lesson: đọc con trỏ 05 và outline 01, đề xuất bài phù hợp; không sinh tất cả bài cùng lúc. Đây là prompt, **không phải lệnh khởi chạy tự động ngay khi mở repo**.

## 1. Đọc và xác định phạm vi

Đọc AGENTS, AI_CONTEXT, module tương ứng trong 01, state/lesson đã có trong 05, bài trước hoặc snapshot yếu nếu thật sự cần. Không đọc thư mục nguồn Java hay bài của người khác. Xác định tiên quyết nào người học đã có, phần nào cần nhắc ngắn, phần nào chưa được dạy.

Đối chiếu gate liên quan ở [09](09_CHUAN_DAU_RA_SE_TOI_THIEU.md): outline mới là khung, phải dạy thật phần đã được giao cho lesson này. Cho phép giới thiệu setup/kiến thức nền tối thiểu trước rồi ghi chỗ học sâu sau; không hỏi ownership/auth internals trước khi đã giới thiệu rule/principal tương ứng. Không lặp toàn bộ 16 gate trong một lesson.

Nếu module cuối M7-4/L03, đọc thêm [08](08_PROMPT_LESSON_CUOI.md). Dùng Goal nếu công cụ hỗ trợ theo AGENTS; không tự đặt token budget hoặc giả tạo trạng thái Goal.

## 2. File phải tạo

- Bài: `Notes/<ID-module>/LESSON_<NN>_<TEN_CHU_DE>.md`, link mục lục và bài trước/sau chỉ khi file có thật; bài sau chưa sinh ghi tên dự kiến, không tạo link chết.
- Đề nếu được yêu cầu: theo 02, `Exams/de-kiem-tra/<topic>__<ngày>__lesson<NN>-lan<N>.md` và `__DAPAN.md`.
- Khi có đề, mặc định `CHUYEN_SAU_MO_RONG`: khó, không chốt số câu trước coverage; có câu liên kết, đổi giả định, failure/debug/trade-off phù hợp lesson. Không sinh lại 8 câu đơn giản vì quen format cũ. Kiến thức mới ngoài bài phải tách nhãn/điểm theo 02.
- Cập nhật cột tài liệu và chi tiết lesson của 05 theo file thật, **không tự ghi đã học/đạt**.
- Nếu file bài cũ tồn tại, đọc trước và giữ version/backup có chủ đích khi cần viết lại; không ghi đè bài nộp, không tạo hàng loạt file rỗng cho mọi lesson.

## 3. Chất lượng mỗi bài

1. **Mục tiêu và phạm vi:** cuối bài hiểu/làm được gì; điều phải nắm và phần chỉ tra cứu; tiên quyết có thật.
2. **Tình huống xuyên bài:** feature nhỏ trong aiproduct, dữ liệu/giả định đầy đủ. Khái niệm mới phải có giải nghĩa dễ hiểu trước API chi tiết.
3. **Bản chất và luồng:** request/data/resource đi qua đâu, ai chịu trách nhiệm, lúc nào mở/đóng tài nguyên, kết quả thành công/lỗi. Sơ đồ/Mermaid có diễn giải từng bước, không thay toàn bộ lời giảng bằng hình.
4. **Ví dụ đủ ngữ cảnh:** nếu dùng code, cho phần model/schema/router/dependency/config cần hiểu; giải thích đoạn quan trọng và kết quả, không in nguyên project không cần thiết. Không bắt tạo lại full app cho một feature nhỏ.
5. **Các nhầm lẫn:** ít nhất những điểm nguy hiểm thuộc bài, có ví dụ trước/sau. Không nhồi mọi internals Python/framework vào một lesson.
6. **Nguồn chính thức và video:** nguồn đúng topic/release đang dùng; video đã xác minh hoặc cụm tìm kiếm ghi rõ. Không bịa tên khóa/URL hoặc cho rằng notebook background đồng nghĩa biết production.
7. **Liên hệ sản phẩm:** thay đổi nào vào capstone nếu người học thực hành, dấu hiệu nghiệm thu, phần chưa làm. AI/model chỉ thêm khi liên quan feature, không trang trí mọi bài bằng RAG.
8. **Kết thúc:** tóm tắt ngắn các quan hệ cốt lõi. CHI_LY_THUYET không thêm câu hỏi/bài tập/đề trá hình. BAI_HOC_KEM_DE trỏ đề riêng, đáp án riêng.

## 4. Tự kiểm trước khi giao

- Đúng Python: type hint/Pydantic/ORM không trộn vai trò; Depends/lifespan có cleanup đúng phạm vi; SQLAlchemy Session không dùng đồng thời; Alembic autogenerate cần review.
- Đúng runtime: `async def` không tự xử lý SDK sync/CPU; job cần durability không giao cho BackgroundTasks như thể queue bền vững.
- Đúng dữ liệu và quyền: transaction/rollback/flush không lẫn, không trả secrets/entity nhạy cảm, ownership không dựa userId client tự khai.
- Đúng hợp đồng: HTTP status/body/schema rõ, paging có sort ổn định, timeout/retry có điều kiện và idempotency, không hứa LLM luôn trả output hợp lệ.
- Đúng coverage đề: phần chính suy luận được từ nền đã học/dữ kiện đủ; mở rộng mới có nhãn và điểm riêng; rubric không giấu yêu cầu thêm; số câu do coverage quyết định, không có trần cố định; tổng từng phần tính đúng, câu trả lời để trống.
- Link local tồn tại, code fence khép, nguồn/version được ghi trung thực. Không đánh dấu app đã chạy nếu chỉ soạn Markdown.
- Đúng lesson cuối: M7-4/L03 có **nguyên văn** lời chúc theo 08 ở cuối bài học, không nằm riêng trong chat hoặc file đề.
- Đúng mức tối thiểu: feature có acceptance criteria và đường kiểm; phần auth/queue/storage không chọn dùng có lựa chọn kiến trúc rõ, không ép xây mọi stack. Nghiệm thu cuối dùng 09; chưa sinh app thì không nói đã đạt các gate.

Nếu thiếu chất lượng, sửa trước khi giao. Cuối lượt báo link bài/đề nếu có, phần đã kiểm và giới hạn còn lại; không tự chấm điểm người học.
