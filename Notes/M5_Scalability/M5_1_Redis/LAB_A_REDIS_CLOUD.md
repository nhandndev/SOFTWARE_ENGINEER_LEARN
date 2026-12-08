# Lab A · Spring Boot trên máy bạn, cache trên Redis Cloud

**Kết quả cần thấy** · Redis Cloud trả PONG. Spring Boot đọc và ghi được cache từ máy bạn. Hai lượt GET liên tiếp chỉ gọi nguồn dữ liệu một lần trong TTL.

```text
curl/Postman → Spring Boot chạy local → public endpoint Redis Cloud
```

## 1. Tạo database cho lab

1. Đăng nhập [Redis Cloud Console](https://cloud.redis.io/). Chọn **New database**, chọn gói phù hợp và đặt tên như `shopcore-cache-lab`. Nếu chỉ dùng gói Free Essentials, dùng dữ liệu giả và credential dùng riêng cho lab. Gói Free Essentials không có TLS theo tài liệu Redis hiện hành. Với kết nối public chứa dữ liệu thật, chọn gói có TLS và bật nó.
2. Khi database sẵn sàng, vào **Connect**. Lấy riêng hostname, port, username và password. Hostname chỉ là tên miền, không chép `redis://` hoặc `:port` vào biến host. Port lấy từ Console, có thể khác 6379. Username thường là `default`; ưu tiên giá trị trong Connect.
3. Mở terminal Bash. Dòng `read -rs` nhập password ẩn và tránh ghi giá trị vào shell history. Dùng tên key riêng cho lab.

```bash
export LAB_REDIS_HOST='<endpoint-host>'
export LAB_REDIS_PORT='<endpoint-port>'
export LAB_REDIS_USER=default
export LAB_REDIS_TLS=false
export LAB_CACHE_PREFIX="m51:cloud:$(date +%s):"
read -rs -p 'Redis Cloud password: ' LAB_REDIS_PASSWORD
echo
export LAB_REDIS_PASSWORD

REDISCLI_AUTH="$LAB_REDIS_PASSWORD" redis-cli \
  -h "$LAB_REDIS_HOST" -p "$LAB_REDIS_PORT" --user "$LAB_REDIS_USER" PING
```

Khối trên cho Free Essentials. Nếu đã bật TLS trên gói hỗ trợ, đặt `LAB_REDIS_TLS=true` và dùng `redis-cli --tls --cacert /đường/dẫn/redis_ca.pem` cùng các cờ host/port/user ở trên. Tải CA từ Console. Với Spring, thêm hai biến dưới đây. Lab chọn TLS xác thực server bằng CA. Nếu database yêu cầu client certificate, làm theo hướng dẫn mTLS trong Redis Cloud.

```bash
export SPRING_DATA_REDIS_SSL_BUNDLE=redis
export SPRING_SSL_BUNDLE_PEM_REDIS_TRUSTSTORE_CERTIFICATE=file:/absolute/path/to/redis_ca.pem
```

[Redis Cloud quickstart](https://redis.io/docs/latest/operate/rc/rc-quickstart/) · [Tạo database Free](https://redis.io/docs/latest/operate/rc/databases/create-database/create-free-database/) · [TLS Redis Cloud](https://redis.io/docs/latest/operate/rc/security/database-security/tls-ssl/) · [Spring Boot properties](https://docs.spring.io/spring-boot/appendix/application-properties/).

## 2. Bật app và quan sát bằng chứng

1. Trong cùng terminal đã export biến, vào folder lab và chạy `mvn spring-boot:run`. Dùng đoạn code trong [Spring Boot lab chung](THUC_HANH_SPRING_BOOT.md).
2. Ở terminal mới, dùng bốn lệnh curl ở mục **Kịch bản chạy chung**. Để thấy thời điểm key biến mất, dừng ở PUT trước khi gửi GET cuối.
3. Từ một shell đã có các biến kết nối, gọi `TTL "${LAB_CACHE_PREFIX}productLists::all"` với cùng cờ client như PING. Bạn cũng có thể dùng Redis Insight theo hướng dẫn Connect để xem key và TTL. Sau GET đầu dự kiến TTL dương. Sau PUT, nếu chưa GET lại, dự kiến TTL bằng `-2`.

Nếu gặp `NOAUTH` hoặc `WRONGPASS`, đối chiếu user/password của **database**. Nếu timeout, xác minh đúng endpoint public, port và đường mạng. Nếu lỗi chứng chỉ, kiểm tra TLS và CA từ Console.

## 3. Kết thúc lab

Dừng app và xóa biến password khỏi shell sau khi dùng. Key của lab tự hết hạn. Nếu database riêng được tạo chỉ để làm bài và bạn không dùng nữa, xóa database đó trên Console. Giữ lại các database đang dùng cho bài khác. Bằng chứng lưu được gồm PONG, hai GET đầu chỉ ra một log đọc nguồn và PUT làm mất key trước khi GET nạp lại. Che credential nếu chụp màn hình.
