# Lab B · Spring Boot trên EC2, cache trên AWS ElastiCache

**Kết quả cần thấy** · EC2 truy cập ElastiCache qua mạng riêng và TLS. Cùng app Lab A tạo hit, miss và invalidation với endpoint AWS.

```text
Máy bạn → SSH vào EC2
          curl trên EC2 → Spring Boot bind 127.0.0.1:18085
                            → TLS tới ElastiCache trong cùng VPC
```

Bài chọn **ElastiCache node-based · Valkey · Cluster mode disabled**, một node với AUTH token và TLS. Valkey chạy các lệnh Redis cần cho lab. Chọn cluster mode disabled để dùng cấu hình một endpoint của app. Kiểm giá theo Region trước khi tạo. EC2, IPv4 công cộng, EBS và ElastiCache có thể phát sinh phí. [AWS deployment options](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/WhatIs.deployment.html) · [Giá ElastiCache](https://aws.amazon.com/elasticache/pricing/).

## 1. Chọn VPC, subnet và security group

- Chọn một VPC trong Region bạn làm lab. Chuẩn bị EC2 Amazon Linux 2023 để chạy Java ở VPC này. Nếu dùng SSH như ví dụ bên dưới, EC2 cần subnet/route cho phép SSH từ máy bạn và có IP public. SG `redis-lab-app` chỉ mở SSH 22 từ IP công cộng của bạn dạng `/32`, cho phép outbound đến cache và mirror package. Nếu đã có đường SSM, bạn có thể dùng nó để truy cập shell mà không mở SSH.
- Tạo SG `redis-lab-cache` cho ElastiCache, inbound TCP **6379** từ **SG `redis-lab-app`**, không dùng IP public của laptop. Chọn cache subnet group trong cùng VPC có subnet phù hợp với lab. Máy public để SSH là EC2; ElastiCache node-based dùng endpoint nội bộ trong VPC.
- HTTP API của app bind loopback. Chạy curl trên EC2, nên không thêm inbound 18085.

[AWS thiết lập kết nối](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/set-up.html).

## 2. Tạo ElastiCache

Trong ElastiCache Console, tạo cache với **Valkey**, **Node-based**, **Cluster mode disabled**. Dùng tùy chọn cấu hình riêng để đặt tên `shopcore-redis-lab`, một node nhỏ theo tùy chọn hỗ trợ ở Region, 0 replica cho lab, subnet group và cache SG vừa nêu. Bật **encryption in transit**, chọn **Required** nếu Console hiện lựa chọn, chọn **AUTH Default User** và đặt token riêng theo yêu cầu AWS. Giữ các lựa chọn phù hợp với lab một node, không bật Multi-AZ/failover yêu cầu replica. Chờ trạng thái **Available**. Sao chép hostname từ endpoint ghi. Với một node có thể cần lấy endpoint trong tab **Nodes**. Port 6379 trừ khi bạn cấu hình khác.

[AWS tạo node-based Valkey](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/SubnetGroups.designing-cluster-pre.valkey.html) · [TLS](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/in-transit-encryption.html) · [AUTH token cho node-based](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/auth.html).

## 3. Build ở máy bạn và chạy trên EC2

Từ folder lab tạo bằng [bài Spring Boot chung](THUC_HANH_SPRING_BOOT.md), trên máy bạn:

```bash
mvn -DskipTests package
scp -i /path/to/lab-key.pem target/redis-cache-lab-1.0.0.jar ec2-user@<ec2-public-ip>:~/
ssh -i /path/to/lab-key.pem ec2-user@<ec2-public-ip>
```

Thay các placeholder trước khi chạy. Trong terminal Bash trên EC2:

```bash
sudo dnf install -y java-21-amazon-corretto-headless redis6
java -version

export LAB_REDIS_HOST='<elasticache-endpoint-host>'
export LAB_REDIS_PORT=6379
export LAB_REDIS_USER=default
export LAB_REDIS_TLS=true
export LAB_CACHE_PREFIX="m51:aws:$(date +%s):"
read -rs -p 'ElastiCache AUTH token: ' LAB_REDIS_PASSWORD
echo
export LAB_REDIS_PASSWORD

REDISCLI_AUTH="$LAB_REDIS_PASSWORD" redis6-cli \
  --tls -h "$LAB_REDIS_HOST" -p "$LAB_REDIS_PORT" PING
java -jar ~/redis-cache-lab-1.0.0.jar
```

CLI nhận token qua biến môi trường, còn Spring gửi user `default` và token qua kết nối TLS. Nếu image/AMI của bạn không có gói `redis6`, dùng `valkey-cli` có hỗ trợ TLS theo phần **Install Valkey CLI** của AWS. [Cài Java 21](https://docs.aws.amazon.com/corretto/latest/corretto-21-ug/amazon-linux-install.html) · [AWS CLI client setup](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/set-up.html).

## 4. Quan sát và xử lý lỗi theo thứ tự

1. PING cần trả `PONG`. Ở phiên SSH EC2 thứ hai, chạy [kịch bản GET → GET → PUT → GET](THUC_HANH_SPRING_BOOT.md#3-kịch-bản-chạy-chung-cho-cả-hai-lab). Hai GET đầu chỉ có một log `SOURCE_READ`. GET sau PUT cho giá 300000 với lượt đọc nguồn mới.
2. Khi cần nhìn TTL, dùng `redis6-cli` với cấu hình TLS/token như lệnh PING. Chép prefix của app từ terminal đầu và dùng `TTL "<prefix>productLists::all"`. So trước và sau PUT. Dừng trước GET cuối để quan sát key biến mất.
3. Nếu timeout, kiểm đúng VPC, DNS endpoint, SG nguồn `redis-lab-app`, inbound cache 6379 và route/NACL nếu dùng cấu hình riêng. Nếu lỗi TLS, dùng hostname thật và cờ TLS. Nếu `NOAUTH` hoặc `WRONGPASS`, kiểm token/user sau khi kết nối TLS đã hoạt động. Nếu báo `MOVED`, đối chiếu mode và endpoint vì bài dùng cluster mode disabled.

## 5. Dọn tài nguyên đúng Region

Dừng app, xóa biến password trong shell, rồi xóa cache lab và kiểm tra resource đã biến mất trong Console. Nếu EC2 chỉ phục vụ bài này, terminate nó và kiểm tra EBS, snapshot hoặc Elastic IP do bạn tạo riêng cho lab. Bỏ snapshot cuối của cache demo nếu xác định không cần giữ dữ liệu. Giữ tài nguyên dùng chung. Lab này triển khai **cache được AWS quản lý**. Spring Boot tự chạy trên EC2 và nguồn Product vẫn là RAM của ví dụ.
