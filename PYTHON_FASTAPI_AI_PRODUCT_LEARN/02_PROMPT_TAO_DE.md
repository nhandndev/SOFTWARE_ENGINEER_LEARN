# Prompt tạo đề — Python/FastAPI cho người làm sản phẩm AI

## Input

```text
topic = <Topic trong module tương ứng của 01_LO_TRINH.md>
lesson = L01 | L02 | L03 | MODULE
che_do = CHUYEN_SAU_MO_RONG | TU_DUY_RONG | NHANH | DAY_DU | THI_LAI
file_bai_hoc = <đường dẫn bài thực sự đã học>
trong_tam = <tùy chọn>
```

Không có bài học thì chưa tự nói đề bám bài đã học. Có thể ra đề diagnostic theo outline khi người học yêu cầu rõ, ghi nhãn diagnostic. Module/topic/lesson lấy từ 01, không dùng danh sách Java ở repo cha.

**Mặc định hiện hành:** `CHUYEN_SAU_MO_RONG`, độ khó cao, **không giới hạn số câu theo một con số cố định**. Số câu do phạm vi kiến thức, mức suy luận và coverage quyết định. Không quay về mặc định 8 câu/40 điểm hoặc dừng ở 20 câu chỉ vì template cũ.

## Phạm vi và format

- Đọc AI_CONTEXT, module liên quan trong 01, 05, bài học và [04](04_MAU_DE_KIEM_TRA.md). Thi lại đọc snapshot gần nhất.
- Đề mới: `Exams/de-kiem-tra/<topic>__<YYYY-MM-DD>__<pham_vi>-lan<N>.md`. Chuẩn hóa L01/L02/L03 thành `lesson01`/`lesson02`/`lesson03`, MODULE thành `module`; không trộn tên `L01`, `lesson1`, `lesson01` cho cùng một hệ thống mới.
- Đáp án + rubric: cùng tên thêm `__DAPAN.md` trước `.md`. Giữ riêng, không điền đáp án vào đề.
- Tìm số lần thi kế tiếp trong **workspace này**, không ghi đè file có bài làm. Dùng ngày hiện tại theo timezone người học; không mặc định ngày trong tên bài mẫu.
- Mỗi câu có `**Trả lời:**` trống. Chỉ dẫn rõ được tra syntax/docs; không tra đáp án. Phân biệt code minh họa với code cần chạy thật.

## Chế độ

| Chế độ | Cách chọn câu và phạm vi | Số câu/điểm |
|---|---|---|
| CHUYEN_SAU_MO_RONG | Bao phủ phần cốt lõi, rồi liên kết, phản biện, biến thể và failure modes; đây là mặc định | Không ấn định; trọng số theo yêu cầu thực |
| TU_DUY_RONG | Quét rộng khả năng hiểu/diễn giải/quyết định, vẫn có tình huống khó | Không ấn định; phủ năng lực liên quan |
| NHANH | Chỉ khi người học xin ngắn hoặc có giới hạn thời gian; ghi rõ phần chưa kiểm | Theo phạm vi/thời gian đã chọn, không coi là đã quét hết nếu chưa phủ |
| DAY_DU | Phủ toàn module/phạm vi được yêu cầu, kết hợp khái niệm, tình huống, đọc/chữa code và thiết kế | Không ấn định hoặc ép một tỉ lệ số câu cố định |
| THI_LAI | Chỉ nhóm sai/thiếu, có biến thể khó để kiểm đã hiểu thật | Theo lỗ hổng; không trần 10 câu, không thêm chủ đề mới để kéo dài |

Mỗi lượt vẫn tạo **một đề hữu hạn**, chốt câu/phần/trọng số khi giao. Không thêm vô hạn các biến thể hoặc đổi mẫu số sau khi người học làm bài. Dừng khi các mục tiêu có bằng chứng kiểm đủ và câu mới không đem thêm năng lực/failure mode đáng kể. Không lặp cùng một ý chỉ để tăng số câu.

Điểm câu có thể khác nhau theo độ phức tạp; ghi từng ý và tổng thực, không ép mọi câu 5đ. Đề dài được chia phần và ghi thời gian dự kiến để làm nhiều buổi, không hạ độ phủ chỉ vì một câu trả lời chat bị dài. Không bắt tự code nguyên project trong một đề tư duy; bài thực hành phải có hợp đồng/nghiệm thu riêng và điều kiện chạy đủ dùng.

`Điểm % = điểm thô / tổng điểm tối đa thực tế của phạm vi đang báo × 100`. Phần chính đạt kiến thức từ 85%; **không làm tròn 84,9 lên đạt**. Tổng tối đa phải tính từ rubric đề này, không mặc định 40/90. Chấm một phần báo cả điểm trên phần đã làm và điểm tạm trên toàn phần chính; không pass phần chính còn bỏ trống. Kiến thức mới chưa dạy được chấm riêng theo quy tắc mở rộng bên dưới.

## Tạo độ khó bằng vấn đề, không bằng sự mơ hồ

Tùy lesson, chọn các chiều phù hợp sau; không bắt nhồi tất cả vào mọi đề:

- Giải thích **vì sao**, nguyên nhân gốc và hệ quả, thay vì chỉ gọi đúng tên khái niệm.
- Trace trạng thái dữ liệu/request/resource qua nhiều bước, cả nhánh lỗi.
- Đưa counterexample cho một phát biểu tưởng đúng; chỉ ra assumption bị thay đổi.
- Liên kết lesson hiện tại với các phần đã học: API–DB–auth–worker–provider, khi thật sự có tiên quyết.
- Phân tích duplicate/retry/concurrency, partial failure, timeout/cancellation hoặc restart theo phạm vi bài.
- So sánh hai thiết kế đều có vẻ hợp lý, chọn theo constraints, giải thích đánh đổi và khi nào nên đổi lựa chọn.
- Đọc/chữa code, query, log, request/response hoặc cấu hình **đủ ngữ cảnh**; chỉ rõ chỗ sai và cách kiểm bản sửa.
- Thiết kế phép kiểm chứng có expected result, không chỉ nói “viết test” hoặc “dùng tool X”.
- Mở rộng tình huống sang dữ liệu lớn, quyền khác, tài nguyên hữu hạn hoặc requirements mới; không chỉ thay tên/ID rồi hỏi lại cùng một ý.

Có thể phối hợp trắc nghiệm cần giải thích lựa chọn, tự luận, trace, phản biện và code/thiết kế nhỏ. Không ép format học thuộc; không giả định chỉ có một đáp án kiến trúc nếu nhiều cách đáp ứng đúng yêu cầu.

## Mở rộng vấn đề và kiến thức mới

1. **Phần chính:** kiến thức đã học, phần tiên quyết đã xác định và tình huống mới cần vận dụng chúng. Được hỏi sâu/khó, liên kết và phản biện; đây là điểm dùng để xét đạt lesson/module theo phạm vi công bố.
2. **Mở rộng bằng suy luận:** đổi giả định hoặc bài toán mà không cần API/chuyên môn chưa cung cấp; vẫn tính trong phần chính nếu giải được từ nền đã học và dữ kiện đề.
3. **Kiến thức mới ngoài bài:** được phép đưa thêm theo mong muốn mở rộng, nhưng gắn nhãn **MỞ RỘNG MỚI**, nêu nền/tài liệu/giả định cần thiết. Có đáp án/rubric và điểm riêng để người học thấy giới hạn hiện tại; không âm thầm trừ vào điểm kiến thức đã dạy hoặc chặn pass phần chính vì chưa biết công nghệ tương lai.
4. Điểm mở rộng không bù lỗ hổng ở phần chính. Báo riêng điểm phần chính và mở rộng; nếu người học muốn một điểm tổng để tham khảo thì ghi đúng trọng số, không dùng nó thay tiêu chí đạt phần chính.
5. THI_LAI chỉ mở rộng tình huống trong nhóm cần vá; muốn học thêm khái niệm mới thì tách khỏi lượt xác nhận vá.

Mọi vế đều phải rõ yêu cầu và đủ dữ kiện. “Khó” không có nghĩa câu chữ rối, code bị giấu, yêu cầu đoán ý tác giả hoặc hỏi ngẫu nhiên toàn bộ SE.

## Chống đề khó hiểu hoặc ngoài bài

1. Mỗi tình huống có mục đích rõ, đầu vào, điều kiện phiên bản/cơ chế nếu ảnh hưởng kết quả. Ghi cụ thể cần trả lời mấy ý.
2. SQL có bảng/schema/data đủ để tính; paging ghi chỉ số bắt đầu, sort ổn định, filter và size; concurrency ghi các request/transaction và trình tự.
3. Đọc/chữa code phải đủ schema/model/router/dependency hoặc giả định liên quan, không đưa một mẩu thiếu ngữ cảnh rồi trừ vì người học không đoán phần bị giấu.
4. Async ghi SDK/driver sync hay async; ORM ghi loại session, boundary; auth ghi kiểu credential và chính sách. Không hỏi Spring/Flyway/HikariCP trong bài Python.
5. Mỗi ý trong rubric phải có yêu cầu tương ứng ở đề. Phần chính bám kiến thức đã học và suy luận từ dữ kiện đủ; phần mới ngoài bài ghi nhãn/điểm riêng như trên. Không dùng câu hỏi mơ hồ “phân tích tất cả”.
6. Nghiêm về đúng đắn, quyền dữ liệu, transaction, lỗi, retry/chi phí; không kiểm thuộc lòng import, mã status ngoài phạm vi hoặc tên API không cần thiết.
7. Có bảng coverage `câu → mục bài học/tiên quyết hoặc nền mở rộng → năng lực → mức suy luận → phần chính/mở rộng mới → điểm` trong đáp án. Chỉ ra trục kiến thức nào chưa kiểm; không nói đã phủ hết chỉ vì đề nhiều câu. Đề THI_LAI không thêm kiến thức mới chỉ để đủ số câu.
8. THI_LAI có mapping từng ý được hỏi về tiêu chí/rubric gốc cần vá, giữ trọng số gốc khi tổng hợp lại phạm vi cũ. Ý đã đủ giữ bằng chứng cũ nếu không bị phản hồi mới phủ định; ý được kiểm lại dùng bằng chứng mới, không cộng cả hai lần. Nếu không map được thì chỉ báo đạt phần vá, chưa tự tính lại điểm toàn lesson.

## Nghiệm thu trước khi giao

Câu hỏi hiểu được nếu không mở đáp án; độ khó cao từ suy luận/failure/trade-off, không chỉ tăng độ dài; không trần số câu hoặc tổng điểm mặc định. Coverage không lặp, rubric cộng đúng từng phần, normalize thống nhất, mở rộng mới có nhãn/điểm riêng. Không lộ đáp án trong đề; link local đúng; không sửa tiến độ học vì vừa tạo đề. Chỉ cập nhật cột tài liệu trong 05 bằng file thực sự đã tạo. Dùng Goal theo AGENTS khi công cụ hỗ trợ.
