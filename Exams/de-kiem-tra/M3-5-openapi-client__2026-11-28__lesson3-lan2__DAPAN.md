# Đáp án và rubric · M3-5 Lesson 03 · Tư duy rộng lần 2

Chấm [đề mới Lesson 03](M3-5-openapi-client__2026-11-28__lesson3-lan2.md): 8×5=40đ, đạt từ 34/40. Điểm % = thô/40×100, không làm tròn dưới 85 thành đạt. Bài chưa hoàn tất chỉ có điểm tạm.

Chấm theo ý nghĩa; không bắt code, tên/version dependency, import alias, nested generic internals hoặc syntax annotations. Không trộn tiêu chí đề cũ ngày 07/10 vào bản này. Các cách thiết kế khác được chấp nhận nếu nêu rõ contract và đáp ứng yêu cầu.

## Câu 1 — Vai trò công cụ (5đ)

**Đủ ý:** OpenAPI là mô tả hợp đồng HTTP; springdoc sinh spec từ metadata Spring; Swagger UI đọc spec/hiển thị và cho gửi request thử; WebClient gửi HTTP outbound, ví dụ gọi hãng. Có mô tả/UI không tự tạo endpoint và nghiệp vụ báo giá.

| Ý | Điểm |
|---|---|
| Vai trò OpenAPI | 1 |
| Vai trò springdoc | 1 |
| Vai trò Swagger UI | 1 |
| Vai trò WebClient khác tài liệu/UI | 1 |
| Không tự xuất hiện implementation/nghiệp vụ chỉ nhờ docs | 1 |

Không bắt định nghĩa nguyên văn; diễn giải đúng chức năng là đủ.

## Câu 2 — Luồng và tác dụng thật (5đ)

**Đủ ý:** Mappings/DTO/metadata → springdoc sinh spec → UI đọc spec → Execute gửi HTTP tới server đích → runtime xử lý và trả kết quả. DELETE có thể xóa thật theo endpoint/quyền/dữ liệu; không có bảo đảm sandbox. Request vẫn chịu Security/validation/nghiệp vụ như request khác.

| Ý | Điểm |
|---|---|
| Từ metadata tới spec rồi UI đúng luồng | 2 |
| Execute gửi HTTP thật tới server đích, không chỉ chạy ví dụ | 1 |
| DELETE có thể có tác dụng thật, cần môi trường phù hợp | 1 |
| Không bỏ Security/nghiệp vụ vì đến từ docs | 1 |

Không yêu cầu kể tên filter, servlet hoặc server config.

## Câu 3 — Hợp đồng dùng được (5đ)

**Đủ ý:** Nêu GET/path; query postalCode và weightGrams bắt buộc, kiểu/format/giới hạn/đơn vị tương ứng; success 200 với fee/currency/provider và ý nghĩa phí; lỗi có status/body rõ, ví dụ 504 code/message để client không hiểu là quote thành công.

| Ý | Điểm |
|---|---|
| Method/path và vị trí query | 1 |
| Hai input bắt buộc, kiểu/format/giới hạn/đơn vị đúng dữ kiện | 2 |
| Success/status và cấu trúc fee/currency/provider | 1 |
| Có contract lỗi và ví dụ phù hợp, không chỉ mô tả success | 1 |

Trong 2đ input: postalCode 1đ, weightGrams 1đ; chấm thành phần theo ý đã nêu. Được tra đề, không đòi thuộc bảng nhiều status.

## Câu 4 — Metadata khác runtime (5đ)

**Đủ ý:** Schema minimum mô tả contract, không tự chặn/sửa Service trả fee âm; cần logic/validation luồng runtime phù hợp và kiểm response. Example 500 chỉ minh họa, không tự tạo default/range; cấu hình default/constraint thật rồi mô tả/kiểm chúng khớp.

| Ý | Điểm |
|---|---|
| Schema không tự enforce/sửa fee âm | 2 |
| Sửa kiểm tra/logic đúng luồng, kiểm response thật | 1 |
| Example không tự là default/range, phải có cơ chế runtime tương ứng | 2 |

Không bắt một annotation runtime cụ thể; không tự khẳng định thêm @Valid bất kỳ sẽ validate mọi output.

## Câu 5 — Tài liệu ẩn khác dữ liệu được bảo vệ (5đ)

**Đủ ý:** Field không hiện trên docs chưa chứng minh JSON không còn field. Cần loại secret khỏi response DTO/serialization thực tế và kiểm HTTP body, không chỉ nhìn UI. Không đưa passwordHash/key vào response là boundary tốt; metadata hidden không thay việc đó.

| Ý | Điểm |
|---|---|
| Nhận ra hidden docs không bảo đảm runtime hết serialize secret | 2 |
| Sửa response DTO/serialization/luồng dữ liệu phù hợp để không trả secret | 2 |
| Kiểm HTTP body thật trước kết luận, không dựa riêng UI | 1 |

Không yêu cầu tên @JsonIgnore hoặc cách tổ chức DTO duy nhất.

## Câu 6 — Mô tả đúng shape phân trang (5đ)

**Đủ ý:** Body thực là object có data, bên trong có content array và metadata page/size/totalElements/totalPages. Docs array ở gốc thiếu các lớp này; client có thể parse sai/vào sai vị trí hoặc không biết trạng thái phân trang. Schema phải mô tả đúng object lồng nhau và array content, không đổi runtime chỉ để hợp một schema sai có sẵn.

| Ý | Điểm |
|---|---|
| Chỉ ra array gốc khác object bọc data | 1 |
| Nêu ảnh hưởng lên việc đọc dữ liệu/phân trang của client | 1 |
| Mô tả đúng data chứa content array | 1 |
| Mô tả metadata page/size/tổng phần tử/tổng trang theo runtime | 2 |

Trong 2đ metadata: mỗi mục đúng 0,5đ. Không bắt ký hiệu Java generic hoặc tạo class wrapper mới nếu type hiện có đã suy ra đúng.

## Câu 7 — Response lỗi cần body đúng (5đ)

**Đủ ý:** Status 504 mô tả kết quả nhưng schema fee/currency/provider mô tả sai body thực code/message; client có thể xử lý lỗi sai. Sửa phần 504 dùng error schema/ý nghĩa đúng, đối chiếu output handler/Advice và HTTP thật. Các lỗi thật sự có cùng cấu trúc có thể tham chiếu một schema dùng chung, không bắt nhân bản cho từng status.

| Ý | Điểm |
|---|---|
| Nhận ra status đúng chưa đủ, schema lỗi khác success và ảnh hưởng client | 2 |
| Sửa schema/body error rồi đối chiếu handler/runtime response | 2 |
| Được tái sử dụng schema nếu cấu trúc phù hợp các lỗi đó | 1 |

Không bắt cú pháp @ApiResponses, $ref hay xây Advice hoàn chỉnh.

## Câu 8 — Phát hiện drift và chọn contract đúng (5đ)

**Đủ ý:** Xem spec/response schema sinh thật, gửi request có kiểm soát và quan sát status/body runtime; so route/input/status/wrapper với hợp đồng mong muốn. UI mở trang chưa chứng minh spec/API đều đúng. Xác định status/shape đúng theo nghiệp vụ rồi sửa implementation hoặc docs tương ứng và kiểm lại; không tự coi code hiện có luôn đúng để sửa docs che bug.

| Ý | Điểm |
|---|---|
| Kiểm spec được sinh và HTTP status/body thật | 2 |
| Chỉ ra lệch 201/200 và body trực tiếp/data wrapper cần đối chiếu | 1 |
| Chọn contract mong muốn, sửa đúng bên và kiểm lại, không hợp thức hóa bug | 1 |
| UI tải được chưa đủ chứng minh contract/runtime đúng | 1 |

Không bắt export file, câu lệnh curl, cấu hình Bearer hay integration test library của Lesson 04.

## Coverage

| Câu | Mục trong Lesson 03 | Trọng tâm |
|---|---|---|
| 1 | 1–2 | Vai trò và ranh giới công cụ |
| 2 | 3 | Luồng tạo/đọc spec và request thật |
| 3 | 5–6 | Hợp đồng input/output/error có nghĩa |
| 4 | 7–8 | Mô tả/constraint/example không tự thành runtime |
| 5 | 8.3 | Boundary dữ liệu nhạy cảm |
| 6 | 10 | Wrapper, array và paging metadata |
| 7 | 9 | Error schema đúng status/body |
| 8 | 11 | Drift, bằng chứng kiểm và quyết định sửa |

Đủ kiến thức bài 3 chưa đồng nghĩa hoàn tất module: còn Lesson 04 và phần thực hành/deliverable chưa được xác minh thì phải ghi đúng như vậy.
