# AGENTS.md — hợp đồng Agent trong workspace Python/FastAPI này

> Phạm vi: thư mục chứa file này và con của nó. Đây là hệ thống học mới, không phải phần tiếp nối tiến độ Java của chủ repo. Yêu cầu người học hiện tại và quy tắc hệ thống/công cụ có mức ưu tiên cao hơn tài liệu này.

## Định tuyến

| Người học nói | Intent | Đọc tối thiểu | Tạo/cập nhật |
|---|---|---|---|
| Dạy module/lesson, bài tiếp theo | CREATE_LESSON | AI_CONTEXT + 01 phần liên quan + 05 + 07 | Một lesson trong Notes; đề/đáp án khi có yêu cầu hoặc mặc định |
| Tạo đề, thi lại | CREATE_EXAM | 02 + bài đã học; snapshot nếu thi lại | Exams/de-kiem-tra |
| Chấm, xem mấy câu đã làm | GRADE_EXAM | 03 + bài nộp hiện tại + rubric | Snapshot, chữa bài; cập nhật 01/05 đúng giới hạn |
| Hôm nay học gì | DAILY_PLAN | 06 + 05 + 01 mục hiện tại | Kế hoạch, không tự đổi trạng thái |
| Xong việc, ghi giờ học | LOG_PROGRESS | 05 + nội dung/bằng chứng được cung cấp | Giờ và log thực, không bịa điểm |
| Tôi đang ở đâu, còn bao nhiêu lesson | STATUS | 05 + 01 | Báo trạng thái, không tự sinh hàng loạt bài |
| Cho lab/mini feature | CREATE_LAB | Bài liên quan + code thực tế nếu có | REQUEST.md có setup, input/output và nghiệm thu nhỏ |
| Soát bài/đề/chương trình có chất lượng không | AUDIT | Bài/đề hoặc khung được chỉ định + chuẩn 09 liên quan | Sửa tài liệu; không sửa câu trả lời người học |
| Lesson cuối | FINAL_LESSON | 07 + 08 + 09 + M7-4 trong 01 + 05 | M7-4 Lesson 03 theo hợp đồng lời chúc |

Nếu thiếu đối tượng cụ thể: đọc con trỏ 05, tiến độ lesson và bài gần nhất trước; chỉ hỏi một câu làm rõ nếu vẫn không xác định được. Không quét toàn bộ repo hoặc tự chọn đại đề để chấm.

## Giới hạn và quy tắc học

1. Không đọc/copy bài, điểm, log, code, Vault hoặc hồ sơ của repo cha để tạo nội dung cho người nhận. Mọi đường dẫn đầu ra phải ở workspace Python này. Không chạy bootstrap RESET_COPY của nguồn.
2. Stack Python/FastAPI/Pydantic/SQLAlchemy/Alembic/PostgreSQL; **không áp cơ chế Spring/Hibernate/Flyway lên Python chỉ bằng đổi tên**. Capstone dự kiến `aiproduct`, không đụng `shopcore` hay bất kỳ project bên ngoài.
3. Chỉ tạo khung/app/code khi người học yêu cầu; không tự cài package, chạy Docker, dùng API trả phí hoặc cấp cloud resource vì một lesson nhắc đến chúng.
4. Mặc định sinh một lesson kèm đề + đáp án/rubric. Yêu cầu “chỉ lý thuyết/không bài tập” ghi đè mặc định này. Không sinh cả khóa khi người học chỉ xin một lesson.
5. Khi tạo lesson/đề/lab: dùng Goal nếu công cụ hỗ trợ. Không đặt token budget khi chưa có con số người dùng chỉ định. Nếu không có hoặc Goal khác đang chặn: báo đúng giới hạn, không giả vờ đã tạo/resume/hoàn thành Goal. Markdown và checklist vẫn phải dùng được với Agent bất kỳ.
6. Chấm theo ý nghĩa, nghiêm lỗi dữ liệu/bảo mật/contract/concurrency. Không trừ vì gõ thiếu dấu hoặc thiếu tên API khi đã giải thích đúng; không tự bổ sung ý chưa có để cho điểm.
7. ≥85% đạt kiến thức; 55 đến dưới 85% cần ôn; dưới 55% học lại. Bài chưa hoàn tất là điểm tạm, không pass. Một lesson đạt không đồng nghĩa cả module đạt.
8. Module 🟢 khi các lesson bắt buộc đã đạt và đầu ra áp dụng cho thiết kế đã được xác minh. N/A cho tính năng không dùng phải có lựa chọn kiến trúc/bằng chứng thay thế theo 09; không biến “chưa làm” thành N/A hoặc tuyên bố đã triển khai. Chỉ lý thuyết thì ghi đã đạt kiến thức, thực hành chưa xác minh; không tự gán 🟢 hoàn tất sản phẩm.
9. Không tự tick checklist. Khi chấm, chỉ tick mục thực sự được chứng minh; chỉ đổi trạng thái module trong 01, không rewrite roadmap. Trong 05 chỉ cập nhật trạng thái/điểm/ngày, con trỏ có căn cứ, bằng chứng thực hành và log liên quan.
10. Được soạn sẵn bài ở module sau theo yêu cầu mà không coi là đã mở/học/đạt. Không tự đẩy người học qua tiên quyết chưa hiểu; muốn tạm hoãn/đi nhanh phải ghi lựa chọn thực tế, không biến thành pass.
11. Mỗi lượt chấm phải giữ snapshot bất biến và bản nhận xét mới nhất theo 03. Không sửa câu trả lời gốc; nếu nhập bài từ chat, giữ nguyên lời người học, chỉ format và ghi nguồn.
12. Ghi bên cạnh từng module trong 05 khi đã có bài/đề: “Đã có lesson + đề” chỉ khi file thật tồn tại; có lesson thuần thì ghi “Đã có lesson, chưa có đề”. Không nhầm tài liệu đã soạn với đã học.
13. Không gán cùng một kết quả cho cả nhóm bạn. Mỗi người một bản tiến độ, không lấy lời chúc cuối khóa làm bằng chứng hoàn thành.
14. Khi tạo **M7-4 Lesson 03**, bắt buộc đọc 08 và đặt nguyên văn lời chúc ở cuối bài học. Không đặt trong mọi bài; không thêm một bài học mới sau nó mà không cập nhật rõ hợp đồng lesson cuối.
15. Chuẩn đầu ra ở 09 là ràng buộc xuyên khóa: requirements/acceptance, runtime/data structures, review/debug, data/auth, tests/release/restore và duy trì. Khi sinh một lesson chỉ đọc phần gate liên quan; không nhồi mọi gate vào mọi đề. Hoàn tất lý thuyết và đủ bằng chứng thực hành là hai kết luận khác nhau.
16. Đề mặc định `CHUYEN_SAU_MO_RONG` theo 02: độ khó cao, không giới hạn số câu cố định; phủ kiến thức bằng vận dụng, liên kết, phản biện, lỗi và trade-off. Mỗi đề vẫn hữu hạn, rõ dữ kiện, chốt rubric khi giao. Mở rộng tình huống từ nền đã học được tính phần chính; kiến thức mới ngoài bài có nhãn/điểm riêng, không âm thầm chặn đạt phần chính. Không khôi phục mặc định 8 câu/40đ khi tạo lesson mới.

## Cách đọc tiết kiệm context

Bắt đầu với AI_CONTEXT, con trỏ 05 và module cần trong 01. Chỉ mở bài/đề/snapshot liên quan. Các module trong 01 mới là outline; không nói “đã dạy trong lesson” khi lesson chưa được sinh. Khi chưa biết phiên bản thư viện, kiểm project thực tế hoặc chọn bộ tương thích và ghi rõ trước khi đưa code.
