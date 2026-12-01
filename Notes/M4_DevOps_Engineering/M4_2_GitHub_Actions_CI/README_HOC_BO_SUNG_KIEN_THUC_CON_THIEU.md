# M4-2 · README học bù kiến thức còn thiếu

> Tài liệu này nối phần bạn đã xem/làm theo trong video Git Flow và GitHub Actions với mục tiêu CI cho Java backend trong roadmap. Mục tiêu là hiểu mỗi bước kiểm tra điều gì và khi nào được publish; không cần thuộc lòng YAML.

## 1. Phần video đã giúp bạn nắm

Video GitHub Actions đã minh họa các ý nền tảng:

- Push hoặc Pull Request có thể kích hoạt workflow.
- Workflow gồm job; job chạy trên runner; trong job có các step.
- CI chạy build/test trên runner sạch, không dựa vào IntelliJ trên máy cá nhân.
- Branch protection có thể yêu cầu các check pass trước khi merge.
- Build/test và deploy là các giai đoạn khác nhau; workflow có thể dùng environment và điều kiện riêng cho deploy.
- Khi deploy lỗi, cần mở log của job/step để tìm nguyên nhân.

Git Flow là chủ đề quản lý nhánh, hữu ích khi làm nhóm nhưng không nằm trong checklist cốt lõi của M4-2. Video triển khai Next.js lên GitHub Pages cũng là ví dụ tốt để hiểu Actions, nhưng không thay thế phần Maven và Docker/GHCR của `shopcore`.

## 2. Bức tranh CI cần hiểu cho `shopcore`

```mermaid
flowchart LR
    A[Push hoặc mở/cập nhật PR] --> B[GitHub chọn workflow và ref]
    B --> C[Runner checkout source]
    C --> D[Setup JDK 21]
    D --> E[Maven verify và test]
    E --> F{Verify thành công?}
    F -->|Không| G[Check đỏ; giữ log/report; dừng publish]
    F -->|Có, nhưng là PR| H[Cho reviewer thấy check xanh]
    F -->|Có và push main| I[Job publish được phép chạy]
    I --> J[Build Docker image]
    J --> K[Push image lên GHCR]
    K --> L[Image đã xuất bản; ứng dụng chưa được deploy]
```

Mỗi bước trả lời một câu hỏi riêng:

1. **Event/ref:** thay đổi nào đang được kiểm? PR và push main có thể đại diện cho các SHA/ref khác nhau.
2. **Runner/setup:** môi trường kiểm có JDK phù hợp POM và source của đúng run không?
3. **Maven verify:** code biên dịch được không, các test được cấu hình có pass không?
4. **Gate:** kết quả nào được phép đi tiếp để xuất bản image?
5. **GHCR:** image của commit nào được lưu trong registry?

CI xanh chỉ có nghĩa là các lệnh/check đã cấu hình pass trên **run và source cụ thể**. Nó không chứng minh business chưa có test là đúng, cũng không có nghĩa ứng dụng đã chạy ở production.

## 3. Chạy đúng kiểm tra Java/Maven

Video dùng `npm ci`, `npm run build`, `npm test` vì ứng dụng mẫu là Node.js. Với `shopcore`, dùng Maven Wrapper trong repository để Maven version theo wrapper của project:

```bash
bash ./mvnw -B -ntp verify -DfailIfNoTests=true
```

- `./mvnw`: gọi Maven Wrapper của project, không phụ thuộc Maven cài trên Mac hay runner.
- `verify`: chạy Maven lifecycle đến phase verify, bao gồm các phase trước đó và plugin/goals đã cấu hình trong POM.
- `-B`: chạy không tương tác, phù hợp môi trường CI.
- `-ntp`: giảm log tải tiến trình dependency.
- `-DfailIfNoTests=true`: tránh coi tình huống không tìm thấy test là một lượt test bình thường; vẫn phải xem số test và kết quả thật.

Runner cần JDK phù hợp `java.version`/compiler target trong POM. `runs-on: ubuntu-latest` chọn hệ điều hành của runner; nó **không tự chọn JDK**. Step `setup-java` mới chọn JDK.

Maven `verify` không tự tạo integration test, JaCoCo gate hay test cho mọi business rule. Trong repo hiện tại, `contextLoads` kiểm Spring context khởi tạo được; chỉ riêng test đó không chứng minh CRUD, duplicate SKU hay bảo mật đều đúng.

## 4. Cache và test report: tối ưu không được làm sai bằng chứng

### Cache Maven

`setup-java` có thể cache Maven local repository (`.m2`) để các lần chạy sau tải lại ít dependency hơn. Cache là dữ liệu có thể tái tạo, không phải kết quả kiểm tra.

- Cache hit: Maven vẫn phải compile/test code mới.
- Cache miss: lần chạy có thể chậm hơn vì tải dependency, nhưng workflow đúng vẫn phải chạy được.
- POM hoặc Maven Wrapper đổi: cache key có thể đổi và miss là bình thường.
- Không để credential, secret, `.env` hoặc dữ liệu production trong cache.

### Test report/artifact

Report như Surefire XML giúp xem test nào fail. Upload report sau khi Maven fail giúp chẩn đoán, nhưng không đổi trạng thái verify thành pass. Nếu compile fail trước khi tests chạy thì có thể chưa có report; lúc đó cần đọc log compile.

Phân biệt nhanh:

| Thứ | Giúp làm gì | Không chứng minh điều gì |
|---|---|---|
| Maven cache | Giảm thời gian tải dependency | Không chứng minh code đã pass |
| Test report | Cho biết test chạy/fail/skip ra sao | Không tự sửa lỗi hay tạo thêm test |
| Workflow artifact | Lưu file output của một run để xem/tải | Không phải secret store hoặc registry image |
| Docker build cache | Tái sử dụng layer/build step | Không phải image đã phát hành |

### Điều kiện đi tiếp

| Tình huống | Verify | Publish image |
|---|---|---|
| PR và verify pass | Có | Không, theo policy M4-2 cơ bản |
| PR và verify fail | Không pass | Không |
| Push main và verify fail | Không pass | Không |
| Push main và verify pass | Pass | Được phép thử publish; login/push vẫn có thể thất bại |

Trong YAML, `needs: verify` thể hiện phụ thuộc/kết quả job; điều kiện event/ref giới hạn publish vào push main. Hai thứ cùng cần: viết job publish bên dưới verify **không tự tạo gate**.

## 5. Build và publish Docker image lên GHCR

Đây là phần video GitHub Pages không dạy. Luồng tối thiểu:

1. Verify job chạy trên PR và push main.
2. Publish job chạy trên runner riêng; runner này phải checkout source lại. Job khác không tự nhìn thấy file/JAR của runner verify.
3. Publish chỉ được chạy sau khi verify thành công và event/ref được phép.
4. Docker Buildx build image từ Dockerfile/context của `shopcore`.
5. Login GHCR bằng `GITHUB_TOKEN` của job và push image.

### Quyền và token

- Verify thường chỉ cần `contents: read`.
- Job publish cần thêm `packages: write`; không cấp quyền ghi package cho toàn workflow nếu chỉ một job cần.
- `GITHUB_TOKEN` do GitHub cấp theo run/job và policy. Bài cơ bản không cần PAT cá nhân hoặc AWS key.
- Nếu GHCR báo denied, kiểm tra tên owner/package, quyền của repository trên package đã tồn tại và policy tổ chức trước khi tăng quyền.
- Không đưa token, JWT secret, DB password vào Dockerfile bằng `ARG`/`ENV`, không `echo` secret ra log.

### Tag image và triển khai

- Tag như `sha-<commit>` giúp nối image với source commit; tag có thể bị ghi đè nếu quy trình cho phép.
- Digest định danh nội dung image cụ thể, phù hợp để ghi bằng chứng chính xác hơn.
- `docker build` thành công chưa có nghĩa push thành công.
- Push GHCR thành công nghĩa image đã nằm trong registry; chưa có nghĩa container production đã được cập nhật.
- CI/publish của M4-2 **không phải CD lên AWS**. AWS deploy thuộc module sau trong roadmap.

Trong ví dụ M4-2, Dockerfile cần có thật trong capstone. Tiến độ hiện ghi Dockerfile M4-1 chưa có trong `shopcore`, vì vậy YAML publish là ví dụ để hiểu luồng và chưa thể kết luận đã chạy thật chỉ từ việc đọc nó.

## 6. Badge, required check và bảo mật

### Badge so với merge gate

- Badge trong README hiển thị trạng thái một workflow theo file, branch và có thể cả event.
- Badge là thông tin nhìn nhanh, không tự chạy workflow và không chặn merge.
- Muốn PR đỏ không merge được, repository cần branch protection/ruleset yêu cầu đúng status check, thường là job `verify`.
- Không chọn job `publish` làm required check cho PR nếu publish được cố ý skip trên PR.

### Những điểm an toàn phải nhớ

- Chỉ cấp permissions cần thiết cho từng job.
- PR từ fork là code không tin cậy; không đổi sang `pull_request_target` rồi checkout/chạy code fork để lấy secrets.
- Không đưa PR title/body trực tiếp thành shell command; đó là input do người ngoài có thể kiểm soát.
- Major action tag dễ đọc nhưng có thể thay đổi; repository production có thể pin full commit SHA đã xác minh và review khi nâng cấp.
- Không nhúng secret production/AWS vào CI build cơ bản nếu job không cần.

## 7. Điều video chưa chứng minh cho bài của bạn

Video cho thấy một quy trình Next.js đã chạy trong repo của video. Nó không tự chứng minh rằng:

- `shopcore` chạy Java 21/Maven verify trên GitHub Actions;
- test trong `shopcore` được phát hiện và chạy đúng;
- cache Maven được cấu hình đúng nhưng không bỏ qua test;
- Dockerfile của `shopcore` build được;
- GHCR nhận image từ đúng commit với quyền phù hợp;
- badge trỏ đúng workflow hoặc branch rule đang chặn merge.

Khi đánh giá bài thực hành, bằng chứng nên gắn cùng run cụ thể: workflow/run URL hoặc ID, event/ref/SHA, command, số tests pass/fail/skipped, kết quả publish, image tag/digest. Nếu chưa làm deliverable, hãy ghi là đã hiểu lý thuyết/video, không gọi là remote pipeline đã hoàn tất.

## 8. Lộ trình học bù ngắn

Bạn không cần học lại toàn bộ phần workflow/runner trong video. Đi theo thứ tự này:

1. Đọc mục 3–4 ở README này, rồi xem [Lesson 02 — Maven, cache và reports](LESSON_02_MAVEN_TEST_CACHE_REPORTS.md).
2. Đọc mục 5, rồi xem [Lesson 03 — Docker/GHCR](LESSON_03_BUILD_PUSH_GHCR.md).
3. Đọc mục 6–7, rồi xem [Lesson 04 — Debug, badge và bảo vệ nhánh](LESSON_04_DEBUG_BADGE_BRANCH_RULES.md).
4. Làm các đề hiện có tương ứng: [đề Lesson 02](../../../Exams/de-kiem-tra/M4-2-ci__2026-10-07__lesson2-lan1.md), [đề Lesson 03](../../../Exams/de-kiem-tra/M4-2-ci__2026-10-07__lesson3-lan1.md), [đề Lesson 04](../../../Exams/de-kiem-tra/M4-2-ci__2026-10-07__lesson4-lan1.md). Mỗi bài có đáp án và rubric cùng tên `__DAPAN.md`; đừng mở trước khi làm.

### Tự kiểm tra mình đã hiểu

- [ ] Vì sao cache hit không cho phép bỏ chạy Maven test?
- [ ] Khi Maven fail, vì sao report có thể được upload nhưng publish vẫn phải bị chặn?
- [ ] PR verify xanh khác push main publish xanh ở điều kiện nào?
- [ ] Vì sao job publish phải checkout lại source?
- [ ] `packages: write` nên đặt ở job nào, và tại sao?
- [ ] Push image lên GHCR khác deploy app ra sao?
- [ ] Badge xanh và required check khác nhau thế nào?
- [ ] Kết quả của video Next.js chưa chứng minh điều gì về `shopcore`?

## 9. Tài liệu chính thức

- [GitHub Actions: build và test Java/Maven](https://docs.github.com/en/actions/tutorials/build-and-test-code/java-with-maven) — lệnh Maven, cache và artifacts.
- [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html) — phase `verify`.
- [GitHub Actions dependency caching](https://docs.github.com/en/actions/reference/workflows-and-actions/dependency-caching) — mục đích và scope của cache.
- [Publish package bằng GitHub Actions](https://docs.github.com/en/packages/managing-github-packages-using-github-actions-workflows/publishing-and-installing-a-package-with-github-actions) — quyền/token cho GHCR.
- [GitHub workflow status badge](https://docs.github.com/en/actions/how-tos/monitor-workflows/add-a-status-badge) — file, branch và event.
- Video bổ sung nếu muốn xem: tìm `GitHub Actions Java Maven verify cache Surefire reports`, `GitHub Actions publish Docker image GHCR GITHUB_TOKEN`, `GitHub Actions required status checks security`. Đây là từ khóa tìm kiếm; chọn video dùng Java/Maven và GHCR, không lấy nguyên workflow Next.js làm cấu hình cho `shopcore`.

> **Nhớ luồng cốt lõi:** PR/push → runner checkout đúng code → Maven verify → lưu report để điều tra → nếu verify pass và là push main thì mới build/push image → badge báo trạng thái; required check mới thực sự chặn merge.
