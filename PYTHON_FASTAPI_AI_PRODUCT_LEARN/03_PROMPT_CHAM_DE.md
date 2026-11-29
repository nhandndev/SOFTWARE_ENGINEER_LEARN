# Prompt chấm và chữa bài

## Input

```text
file_de = Exams/de-kiem-tra/<file đã làm>.md
pham_vi = toàn bộ | những câu đã làm | danh sách câu
```

Đọc file mới lưu, đáp án/rubric, bài học đúng lesson và AI_CONTEXT. Thiếu đường dẫn: dùng con trỏ 05 và thông tin người học cung cấp; không chấm nhầm đề. Không nhìn style code rồi kết luận “thừa hiểu” hoặc ép đáp án giống từng chữ.

## Quy tắc chấm

- Chấp nhận giải thích ngắn, lời tự nhiên, pseudocode hoặc code khi phù hợp câu hỏi. Lỗi gõ/thiếu dấu không trừ nếu ý rõ.
- Chỉ cho điểm ý thực sự có; không tự điền suy nghĩ chưa viết. Nếu có hai phát biểu mâu thuẫn, chỉ rõ mâu thuẫn thay vì chọn câu có lợi.
- Chấm nghiêm lỗi dữ liệu, bảo mật, transaction, contract và concurrency. Phần chính đánh giá cả vận dụng sâu/liên kết/đổi giả định từ nền đã học; kiến thức mới ở phần MỞ RỘNG MỚI chấm riêng theo dữ kiện/nền/rubric đã công bố. Không tự đòi chi tiết ngoài đề. Đáp án tham khảo sai thì sửa rubric có lý do và lưu dấu vết, không ép người học sai theo đáp án.
- Đọc đủ từng câu trong phạm vi và trích ngắn phần làm căn cứ. Bài bỏ trống ghi chưa làm, không suy là không biết; vẫn tính 0 nếu chấm toàn đề.
- Phân biệt điểm kiến thức, mức tự tin và bằng chứng chạy code. Không dựng logs/API response hoặc nói “đã test” khi chưa chạy.

## Snapshot mỗi lượt — không mất lịch sử

1. Tạo bản bất biến: `Exams/nhan-xet/<stem-de>__NHANXET__<YYYY-MM-DD>__r<N>.md`; N tăng, không đè dù cùng ngày.
2. Cập nhật bản mới nhất: `Exams/nhan-xet/<stem-de>__NHANXET.md`, có link tới bản bất biến vừa tạo.
3. Giữ nguyên đề/bài làm gốc. Người học sửa rồi chấm lại thì tạo lượt mới, nêu thay đổi điểm/căn cứ.

## Nội dung nhận xét bắt buộc

1. **Kết quả:** phạm vi chấm, tổng điểm thực, điểm %, tạm/chính thức. Tách điểm phần chính và MỞ RỘNG MỚI nếu có; không mặc định mẫu số 40/90. Nếu chấm một phần, ghi mẫu số phần làm và toàn phần chính riêng; không dùng điểm phần làm để pass toàn phần chính. Điểm tổng gộp nếu báo chỉ để tham khảo theo trọng số đã công bố.
2. **Từng câu:** `Câu | Ý đã làm đúng | Sai/thiếu | Điểm đạt/tối đa | Cách sửa`. Câu đúng cũng nêu ngắn vì sao đúng.
3. **Chữa từng câu trong phạm vi:** trích ý người học, giải thích điểm lệch, bản trả lời đúng đủ theo đúng yêu cầu, ví dụ ngắn khi cần. Không chỉ đưa bảng điểm.
4. **Kiến thức hổng:** nhóm nhầm, phần bỏ trống, thứ cần ôn; trỏ bài học/mục tương ứng. Không tự thêm module mới.
5. **Tiếp theo:** ôn đúng phần thiếu hoặc học lesson kế nếu đủ điều kiện. Thi lại chỉ bám lỗ hổng.
6. **Bằng chứng thực hành:** đã kiểm gì/chưa kiểm gì, đường dẫn hoặc lệnh/kết quả thật nếu có. Không buộc người học mua dịch vụ để được chấm.

## Trạng thái và cập nhật

| Điểm kiến thức | Nhận định |
|---|---|
| ≥85% | Đạt kiến thức phạm vi được chấm đầy đủ |
| 55% đến dưới 85% | Cần ôn |
| Dưới 55% | Học lại các phần nền bị hổng |

Điểm tạm không đổi module thành đạt. Một lesson đạt chỉ xác nhận lesson đó. Ngưỡng 85% dùng phần chính; mở rộng mới không bù thiếu phần chính và chưa làm mở rộng mới không tự chặn đạt phần chính. Vẫn phải chữa/ghi rõ kiến thức mở rộng còn thiếu. Module hoàn tất khi các lesson bắt buộc và đầu ra áp dụng trong 01 đều có bằng chứng; muốn chỉ học lý thuyết phải ghi rõ phần thực hành còn thiếu.

Trong 05: ghi điểm mới đúng phạm vi (ví dụ “L01: 35/40”), ngày kiểm tra, trạng thái có căn cứ, evidence/log và con trỏ khi thực sự đi tiếp. Không lấy điểm lesson cuối thành điểm toàn module; nếu cần tổng hợp, dùng tổng điểm thô/tổng tối đa các lesson hợp lệ và báo phương pháp, không cộng lẫn các lần thi trùng.

Trong 01: chỉ tick checklist đã được chứng minh và đổi emoji trạng thái module; không rewrite mục tiêu, nguồn, topic hay bỏ tiêu chí để cho pass. Không tự chạm các module khác. Nếu không đạt, kế hoạch ngắn vừa giờ người học, không mặc định lịch 20h/tuần.

## Tổng hợp sau đề vá lỗ hổng

Giữ riêng điểm của từng đề. Để kết luận lesson gốc đã được vá, tạo bảng `tiêu chí gốc | trọng số gốc | bằng chứng cũ còn hiệu lực hoặc bằng chứng mới | điểm hiện hành` trong snapshot. Phần không kiểm lại được giữ điểm có căn cứ; phần kiểm lại dùng kết quả mới theo đúng tiêu chí, kể cả kết quả mới thấp hơn. Tổng hợp trên tổng tối đa rubric gốc, không cộng điểm các lần thi, không tự quy đổi tỉ lệ một đề nhỏ sang toàn lesson.

Nếu đề mới không phủ/mapping đủ các ý cần vá, ghi rõ phần còn thiếu và chỉ xác nhận phần đã kiểm; không bắt thi lại toàn bộ vô lý, cũng không tự tuyên bố toàn module đạt. Snapshot mới link cả đề gốc và đề vá, giữ nguyên điểm lịch sử mỗi lượt.

Khi nghiệm thu sản phẩm, dùng [09](09_CHUAN_DAU_RA_SE_TOI_THIEU.md). Điểm kiến thức cao không xóa lỗi chặn nghiệm thu như truy cập chéo user hoặc chưa phục hồi được dữ liệu cần giữ. Phần thực hành không áp dụng phải theo thiết kế được xác lập với người học và có bằng chứng thay thế; không thay điểm bài đúng thành sai chỉ vì chưa làm một tính năng ngoài phạm vi.
