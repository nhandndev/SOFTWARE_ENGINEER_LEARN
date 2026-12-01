# Quy tắc chấm M4-3

Theo cách học hiện tại, kiểm xem người học hiểu test/coverage đang chứng minh gì và giới hạn ra sao; không yêu cầu viết lại test suite hoặc cấu hình JaCoCo/CI cho phần lý thuyết. Có thể đọc tình huống/pseudocode; không coi điểm đề là bằng chứng gate thật đã chạy.

1. Mỗi đề8×5=40đ, normalize điểm/40×100. Đạt34/40; không làm tròn để pass.
2. Chấm ý nghĩa đúng: given/action/result, nguyên nhân, phạm vi chứng minh và cách sửa. Nhớ tên API không thay lập luận; pseudocode chính xác được nhận.
3. Đủ mọi vế đã hỏi mới5/5. Đúng output nhưng giải thích sai mock/transaction/gate mất điểm đúng tiêu chí, không trừ lặp lỗi ở tiêu chí không liên quan.
4. Không có điều kiện fail ẩn hay tự cap toàn đề. Mọi điểm đều trong câu hỏi và được dạy. Lời khuyên mở rộng ghi rõ không là điểm riêng.
5. Lỗi bản chất: viết code trước rồi gọi là TDD; Red do sai import được coi là phát hiện bug; mock repository chứng minh SQL; contextLoads chứng minh CRUD; coverage=đúng nghiệp vụ; report tự chặn build; verify tự bật Failsafe; skipTests=test pass; thiếu exec được coi0% đã check; xóa Service khỏi scope để “đạt70”.
6. Không suy diễn phần chưa viết vì người học từng làm dự án. Nhận xét mỗi câu phải có được gì, thiếu/sai gì, điểm từng ý và đáp án chuẩn dễ hiểu.
7. Không ép exact assertion syntax, tên mock hoặc patch version; yêu cầu metric/scope/threshold rõ khi đề hỏi. Cách khác tương đương an toàn được tính.
8. Khi chấm tạo snapshot theo03/AGENTS; giữ bài làm gốc. Soạn đề không tự đánh dấu học viên đạt hoặc deliverable đã xong.
