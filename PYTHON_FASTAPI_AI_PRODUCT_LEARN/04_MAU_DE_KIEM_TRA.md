# Template đề, đáp án và snapshot

> Đây là format với placeholder, không phải bài kiểm tra đã sinh. Thay phần trong `<...>` khi tạo đề thật theo 02. Không chép placeholder thành kiến thức/câu trả lời người học.

## A. File đề

```markdown
# <Module> · <Lesson> — <Tên phạm vi>

Chế độ: <CHUYEN_SAU_MO_RONG mặc định hoặc chế độ được yêu cầu>.
Số câu: <N thực tế theo coverage, không có trần cố định>.
Phần chính: <N1> câu, <T1> điểm; đạt kiến thức từ 85% phần chính.
MỞ RỘNG MỚI nếu có: <N2> câu, <T2> điểm, chấm riêng.
Thời gian gợi ý theo phần: <...>; có thể làm nhiều buổi nếu đề dài.
Bài học: [<tên>](<đường dẫn tương đối đúng>).
Hướng dẫn: được tra cú pháp, trả lời bằng ý nghĩa; không tra đáp án.

## Giả định và dữ kiện chung
<Stack/version nếu liên quan; model/schema, data, policy, setup đủ dùng.>

## Câu 1 — <Tên tình huống> (<điểm>đ)
<Dữ kiện cụ thể và yêu cầu chia thành các ý rõ.>

**Trả lời:**

<Lặp theo coverage, không chốt số câu trước hoặc đưa lời giải.>

## MỞ RỘNG MỚI — chỉ khi có kiến thức ngoài nền đã học
<Ghi nền/tài liệu/giả định được cung cấp; số câu và điểm riêng.>
<Mỗi câu có Trả lời trống như phần chính.>
```

## B. File đáp án riêng

```markdown
# Đáp án và rubric · <đề>

## Coverage
| Câu | Mục bài học/tiên quyết hoặc nền mở rộng | Năng lực/mức suy luận | Phần chính/mở rộng mới | Điểm |
|---|---|---|---|---|
| <...> | <...> | <...> | <...> | <...> |

## Câu 1
Đáp án đủ: <...>
Chia điểm: <ý A: ađ; ý B: bđ; tổng đúng điểm câu>.
Chấp nhận tương đương: <...>
Lỗi cốt lõi: <...>
Không yêu cầu: <chi tiết ngoài scope nếu dễ gây nhầm>.
```

## C. Snapshot chấm bài

```markdown
# Nhận xét <đề> — lượt <N>, ngày <YYYY-MM-DD>
Nguồn bài làm: <đường dẫn/version hiện tại>. Phạm vi: <...>.
Điểm thô: <đạt>/<tối đa>. Điểm %: <...>. Tạm/chính thức: <...>.
Nếu có mở rộng mới: <điểm chính/tối đa chính> và <điểm mở rộng/tối đa mở rộng> riêng.

| Câu | Ý đúng | Sai/thiếu | Điểm | Cách sửa |
|---|---|---|---|---|
| <...> | <...> | <...> | <...> | <...> |

## Chữa từng câu
<Câu nào cũng nêu căn cứ; câu thiếu/sai có bản trả lời đúng đủ.>
## Học lại
<Nhóm hổng → mục bài học → cách nhớ/ví dụ → bước kế tiếp.>
## Thực hành
<Bằng chứng thật; phần chưa xác minh.>
## Thay đổi so với lần trước
<Nếu có; không xóa snapshot cũ.>
```
