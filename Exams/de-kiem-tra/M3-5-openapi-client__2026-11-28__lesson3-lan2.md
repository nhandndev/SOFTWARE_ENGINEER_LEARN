# M3-5 · Lesson 03 — OpenAPI và API contract · Tư duy rộng

**8 câu × 5 điểm = 40đ; đạt kiến thức từ 34/40 = 85%.** Thời gian gợi ý 30–45 phút, không phải tiêu chí chấm.

Bài học: [Lesson 03 viết lại 28/11/2026](../../Notes/M3_API_Security/M3_5_OpenAPI_Client/LESSON_03_OPENAPI_SPRINGDOC_CONTRACT.md).

Trả lời bằng lời, được tra bài. Không cần code, thuộc tên/version dependency, địa chỉ docs hay syntax annotation. Nêu ý đúng và lý do; không cần kể mọi chi tiết triển khai. Chưa mở đáp án nếu muốn tự làm.

## Hợp đồng minh họa

API `GET /api/shipping/quote` nhận query postalCode (String đúng 6 chữ số) và weightGrams (Integer 1–30000, gram), cả hai bắt buộc.

Success 200: `{"fee":25000,"currency":"VND","provider":"demo-carrier"}`; fee không âm. Lỗi có status phù hợp và body code/message, ví dụ timeout local 504 trả `{"code":"SHIPPING_PROVIDER_TIMEOUT","message":"Chưa lấy được báo giá đúng thời hạn"}`.

Đây là quy ước của đề, không phải mọi API bắt buộc có cùng body/status. Các câu độc lập; không yêu cầu cấu hình Bearer/export của Lesson 04.

## Câu 1 — Ba tên có phải cùng một thứ? (5đ)

Một bạn nói: “Có Swagger UI là có sẵn API báo giá và code gọi hãng rồi; OpenAPI, springdoc, WebClient cũng chỉ là cách gọi khác nhau.”

Phân biệt vai trò của OpenAPI, springdoc và Swagger UI; WebClient khác chúng ở việc gì? Có docs/UI thì nghiệp vụ báo giá tự xuất hiện không?

**Trả lời:**

## Câu 2 — Từ source tới nút Execute (5đ)

Nhóm có Controller/DTO và metadata mô tả endpoint. Em giải thích ngắn đường đi từ chúng đến spec, UI, rồi lúc người dùng bấm Execute gửi request.

Nếu thao tác được chọn là DELETE trên môi trường thật, có thể xóa dữ liệu thật không? Request thử có được bỏ qua Security/nghiệp vụ chỉ vì xuất phát từ trang docs không?

**Trả lời:**

## Câu 3 — Frontend cần biết những gì? (5đ)

Frontend chỉ được gửi đường dẫn `/api/shipping/quote` và câu “response có phí”. Theo hợp đồng chung của đề, hãy bổ sung các nhóm thông tin cần thiết để họ gọi đúng và xử lý kết quả: cách gọi/input, đơn vị/giới hạn, success và lỗi.

Không cần viết OpenAPI JSON hoặc liệt kê mọi mã lỗi; có thể trả lời bằng bảng/bullet và một ví dụ lỗi đã cho.

**Trả lời:**

## Câu 4 — Mô tả có tự biến thành luật runtime? (5đ)

DTO có mô tả `minimum=0` trong `@Schema`, nhưng Service tạo fee=-1 và không có kiểm tra chặn ở luồng thực thi. Một query khác chỉ có example weightGrams=500 trong docs.

1. Chỉ nhờ `@Schema`, có chắc fee âm bị chặn/sửa trước khi trả không? Nếu không thì phải sửa/kiểm ở đâu?
2. Example 500 có tự là default hoặc giới hạn của query ở runtime không? Muốn có default/validation thật thì cần gì?

**Trả lời:**

## Câu 5 — Ẩn trên docs đã hết lộ dữ liệu? (5đ)

Một response đang chứa passwordHash hoặc API key khi serialize ra JSON. Đồng đội thêm `@Schema(hidden=true)` để Swagger UI không còn hiện field, rồi kết luận đã xử lý xong rò rỉ.

Em đánh giá thế nào? Cần sửa phần nào và kiểm bằng chứng gì trước khi nói đã an toàn? Không cần thuộc annotation Jackson.

**Trả lời:**

## Câu 6 — Array hay object phân trang? (5đ)

Runtime trả:

```json
{"data":{"content":[{"id":10,"name":"Keyboard"}],"page":0,"size":10,"totalElements":25,"totalPages":3}}
```

Docs chỉ ghi response là array Product ở body gốc. Sai lệch này ảnh hưởng client thế nào? Schema nên mô tả lại những lớp cấu trúc và metadata nào? Không cần giải thích Java generics.

**Trả lời:**

## Câu 7 — Có status lỗi nhưng body schema vẫn là success (5đ)

Theo hợp đồng đề, timeout trả 504 với code/message. Docs có mục 504 nhưng gán schema fee/currency/provider giống success 200. Đồng đội nói: “Có ghi 504 rồi là đủ.”

Vì sao chưa đủ? Em sẽ sửa phần mô tả response và đối chiếu với phần nào trong app? Các lỗi dùng chung code/message có được tái sử dụng một schema không?

**Trả lời:**

## Câu 8 — Giao diện docs mở được có chứng minh API đúng không? (5đ)

UI tải được trang HTML. Một endpoint tạo mới được docs ghi 201 và body trực tiếp, nhưng HTTP thật trả 200 và body bọc data.

Em sẽ kiểm/đối chiếu những gì để xác định và sửa sai lệch? Có phải chỉ cần thấy UI mở được hoặc sửa docs theo code hiện tại là chắc xong không? Giải thích ngắn.

**Trả lời:**

---

Lưu bài rồi nhờ chấm đúng file này. Bài chưa làm đủ chỉ có điểm tạm; điểm lesson không tự xác nhận deliverable/module hoàn tất. Sau lesson này còn Lesson 04, là bài cuối M3-5.
