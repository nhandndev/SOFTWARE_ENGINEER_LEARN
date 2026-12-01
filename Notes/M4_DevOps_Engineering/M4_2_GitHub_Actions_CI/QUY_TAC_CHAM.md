# Quy tắc chấm M4-2

Theo cách học hiện tại, đề kiểm cách suy luận về event, runner, gate, quyền và artifact; chấp nhận lời/pseudo-YAML, không yêu cầu tự triển khai workflow/GHCR để đạt phần lý thuyết. Không đánh đồng kiến thức đạt với remote workflow đã chạy.

1. Mỗi đề 8 tình huống × 5đ = 40đ. Điểm quy đổi = điểm thô / 40 × 100; đạt từ 34/40. Không làm tròn để pass.
2. Chấm theo ý nghĩa, nguyên nhân và cách kiểm. Được dùng lời/pseudo-YAML, không bắt thuộc versions, flag hoặc spelling hoàn hảo.
3. Đúng phần nào có điểm phần đó. Không suy diễn phần chưa viết từ việc “đã làm project”; nhận xét phải ghi được gì, thiếu gì và câu trả lời chuẩn.
4. Không có điều kiện fail bí mật. Mọi ý cần điểm phải xuất hiện trong câu hỏi và đã được dạy trong lesson tương ứng.
5. Các lỗi bản chất mất điểm đúng rubric: workflow file đặt sai gốc repo; jobs tự chia sẻ file; cache hit nên bỏ test; skipTests là test pass; không needs vẫn đảm bảo thứ tự; PR có quyền publish như main; push image là deploy; badge thay branch protection.
6. Cách thiết kế khác được chấp nhận nếu an toàn, nêu giả định và đáp ứng yêu cầu. Không bắt dùng đúng một registry/action nếu tư duy tương đương.
7. Khi chấm phải tạo snapshot theo quy tắc dự án. Bộ đề được soạn sẵn không đổi trạng thái học, không tick checklist hay ghi nhận capstone đã làm.
