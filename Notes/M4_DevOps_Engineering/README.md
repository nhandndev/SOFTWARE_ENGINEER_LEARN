# Chặng4 · DevOps & Engineering

Tài liệu chuẩn bị sẵn, tiến độ thực tế vẫn theo `05_TIEN_DO.md`. Không tự đánh dấu đã mở/đạt module hoặc capstone.

Đọc [bản đồ học M4 theo tư duy](HOC_M4_THEO_TU_DUY.md) trước để thấy mối nối giữa Docker, CI, test/coverage và logging/architecture. Video chỉ là phần hình dung; 16 lesson bên dưới là nội dung chính, mỗi lesson có đề và đáp án. Theo hướng học hiện tại, có thể chốt **phần kiến thức** mà không làm project; không ghi nhận deliverable đã chạy/merge nếu chưa thực hiện.

- [M4-1 · Docker & Compose](M4_1_Docker/README.md): bốn lesson từ image/container đến multi-stage, topology và debug.
- [M4-2 · GitHub Actions CI](M4_2_GitHub_Actions_CI/README.md): bốn lesson từ sự kiện và runner đến Maven gate, GHCR và chẩn đoán workflow.
- [M4-3 · TDD & Coverage](M4_3_TDD_Coverage/README.md): bốn lesson về test-first, tầng test, JaCoCo và CI gate; mỗi lesson có đề, bài giải và rubric.
- [M4-4 · Logging & Hexagonal](M4_4_Logging_Hexagonal/README.md): bốn lesson về log an toàn, requestId/MDC, structured JSON và Ports & Adapters; mỗi lesson có đề, bài giải và rubric.

CI ở M4-2, TDD/coverage ở M4-3, logging/architecture ở M4-4; không nhồi Kubernetes/AWS deployment vào Docker cơ bản.
