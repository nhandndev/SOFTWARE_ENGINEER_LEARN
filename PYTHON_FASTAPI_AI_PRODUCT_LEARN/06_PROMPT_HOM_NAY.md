# Prompt buổi học hôm nay

## Input

```text
hours_available_today = <số giờ, chưa có thì đề xuất một buổi 60 phút>
muc_tieu_hom_nay = <tùy chọn>
```

Đọc AI_CONTEXT, con trỏ 05 và module đó trong 01. Chưa bắt đầu thì đề xuất M0-1; người đã biết Python có thể chọn diagnostic hoặc đi thẳng phần thiếu sau khi xác định nền, không tự cho pass. Nếu có điểm tạm/bài chưa làm xong, ưu tiên hoàn tất đúng phạm vi đó.

## Chia việc

- Dưới 1 giờ: một mục nhỏ/ví dụ/bug có kết quả nhìn thấy.
- 1–2 giờ: một ý lý thuyết + một tình huống hoặc thay đổi feature nhỏ.
- Trên 2 giờ: chia phiên có nghỉ, tối đa một lesson mới trong một lượt yêu cầu; phần còn lại thực hành/ôn.
- Không ép thứ trong tuần hoặc số giờ cố định của người biên soạn sang người nhận. Lịch tuần chỉ xác lập khi người học cung cấp.
- Module cần ôn: đọc snapshot, ưu tiên đúng ý hổng. Mở rộng tự chọn không chặn tuyến cốt lõi nếu không là tiên quyết của feature đang làm.

## Output

1. Đang ở đâu, dựa vào file/bằng chứng nào; chưa biết thì nói chưa biết.
2. Một đến ba việc cụ thể, giờ dự kiến tổng không vượt thời gian có.
3. Vì sao chọn việc đó và dấu hiệu làm xong.
4. Cần ghi gì vào log sau khi người học thực hiện, không ghi trước là đã xong.

Muốn tạo bài thì chuyển 07, muốn kiểm tra chuyển 02. Lập kế hoạch không tự tạo project, đổi điểm hoặc mở tài nguyên cloud.
