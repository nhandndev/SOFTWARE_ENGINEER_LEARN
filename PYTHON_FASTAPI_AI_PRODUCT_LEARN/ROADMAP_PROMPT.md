# Prompt bàn giao hoặc tái tạo bộ khung

> Dùng khi chuyển cho người học/Agent khác. Không dùng để dịch hàng trăm bài Java hoặc reset repo của ai.

```text
Tôi muốn học Software Engineering để xây sản phẩm từ nền AI/ML,
theo Python → FastAPI. Hãy dùng các file trong bộ khung này làm đặc tả.
Tái tạo README, AGENTS, AI_CONTEXT, 01–09 và ROADMAP_PROMPT
ở một thư mục đích mới/trống mà tôi chỉ định.

Chỉ tạo roadmap outline, prompt/template, tiến độ trống và thư mục chứa
bài/đề/nhận xét/nhật ký. Không sinh bài học chi tiết, đề thực tế, đáp án,
code app, cài thư viện, chạy Docker hoặc copy nội dung học cá nhân cũ.

Giữ 41 module của 01, 27 cốt lõi/14 mở rộng, các topic/lesson ID nhất quán.
Giữ 09_CHUAN_DAU_RA_SE_TOI_THIEU.md và coverage gate tương ứng trong 01:
yêu cầu/acceptance, dữ liệu/chi phí, terminal/network, review/debug,
data/auth, file/URL khi có, dependency updates, test/release/restore.
Chọn một auth/execution model phù hợp, không ép dựng mọi lựa chọn.
Đề mặc định CHUYEN_SAU_MO_RONG: độ khó cao, không giới hạn số câu
cố định; phủ kiến thức bằng vận dụng, liên kết, phản biện/failure modes.
Kiến thức mới ngoài bài được ghi nhãn và chấm riêng; không lặp câu,
không đưa câu hỏi thiếu dữ kiện hoặc khôi phục giới hạn 8 câu/40đ.
Những phần Java được thiết kế lại bằng Python: Depends/lifespan,
Pydantic, SQLAlchemy, Alembic, pytest, async/worker theo đúng cơ chế.
Không mang điểm, giờ, quyết định skip, lịch học, Vault path hoặc
capstone đã làm của người khác vào bản mới. Capstone dự kiến aiproduct.

Đọc 08_PROMPT_LESSON_CUOI.md và giữ nguyên hợp đồng M7-4/L03,
để khi sinh lesson cuối nó kết thúc bằng lời chúc cho Nguyên, Ban,
Hùng, Tô Dân, chị Tâm. Chưa tạo lesson cuối ở bước khởi tạo.

Kiểm module/topic giữa 01 và 05, mọi điểm/ngày trống, không checklist
nào đã tick, không lesson/đề thật hoặc code bị lẫn, link nội bộ đúng.
Nếu đích đã có tiến độ/bài làm thì không ghi đè; tạo đích khác hoặc
hỏi rõ phạm vi cần sửa. Không xóa dữ liệu nguồn hoặc thư mục cha.
```

## Khi chỉ có file này thay vì cả bộ

File này chỉ là prompt định tuyến, **không chứa đủ roadmap để tái tạo y hệt**. Cần cung cấp tối thiểu `01_LO_TRINH.md`, `AI_CONTEXT.md`, `AGENTS.md`, `08_PROMPT_LESSON_CUOI.md` và `09_CHUAN_DAU_RA_SE_TOI_THIEU.md`, hoặc gửi nguyên thư mục như README hướng dẫn. Không giả vờ biết outline/điểm người nhận từ một cuộc chat khác.

## Nghiệm thu bộ khung

- Đủ 13 file Markdown quản lý ở root; 01–09 gồm lesson generator, lời chúc cuối và chuẩn đầu ra SE.
- 41 ID/topic trong 01 và 05 trùng nhau, không duplicate; phân tuyến đúng tổng 27/14.
- Tất cả tiến độ học/thực hành ban đầu chưa xác nhận, tài liệu chi tiết chưa sinh.
- Notes, Exams/de-kiem-tra, Exams/nhan-xet và Progress chỉ có `.gitkeep` khi gửi Git.
- Không có đường dẫn máy người gửi hoặc phụ thuộc repo cha; không có lời giải/bài làm cũ.
- Chưa có app `aiproduct`, chưa cài dependency hoặc tạo cloud resource.
