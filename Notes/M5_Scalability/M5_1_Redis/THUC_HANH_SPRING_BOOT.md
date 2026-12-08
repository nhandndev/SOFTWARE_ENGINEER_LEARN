# M5-1 · Spring Boot cache danh sách Product

Mở bài này sau khi đã hiểu Redis dùng để làm gì. Chạy cùng một backend trong [Lab A · Redis Cloud](LAB_A_REDIS_CLOUD.md) và [Lab B · AWS ElastiCache](LAB_B_AWS_ELASTICACHE.md). Java 21, Maven, Spring Boot 4.1.1 như shopcore. Mẫu chạy trong thư mục tạm để bạn có thể thử mà không sửa capstone.

## 1. Một request đi như thế nào?

```text
 GET /products → Controller → Spring Cache proxy → Redis
                                hit → trả DTO đã lưu
                                miss → Catalog.list() → nguồn gốc → trả DTO
                                      ↳ proxy lưu kết quả vào Redis kèm TTL

 PUT /products/42/price → Catalog.updatePrice() → đổi giá ở nguồn gốc
                         → method thành công → proxy xóa key danh sách
```

- **String và Hash**. Trong lab, key `m51:v1:productLists::all` giữ nguyên một DTO dưới dạng chuỗi JSON. Hash phù hợp khi muốn thao tác từng field bằng `HSET` và `HGET`. Hai kiểu đều có thể đặt TTL ở cấp key. Lệnh `SET m51:demo:hello world EX 60` đặt một String có TTL trong cùng thao tác. [Redis data types](https://redis.io/docs/latest/develop/data-types/).
- **TTL và invalidation**. TTL tự làm key hết hạn sau một khoảng thời gian. Invalidation chủ động bỏ kết quả cũ khi dữ liệu gốc đổi. Sau PUT, lần GET đầu tiên phải đọc lại nguồn gốc ngay cả khi TTL cũ chưa hết. [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside/).
- **Spring Cache**. `@EnableCaching` bật interceptor. `@Cacheable` cho phép hit bỏ qua body method. `@CacheEvict` mặc định chạy sau khi method trả thành công. Controller gọi Service qua bean Spring để qua proxy. Gọi `this.list()` bên trong cùng bean thường bỏ qua proxy. [Spring Cache annotations](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html).
- **Nguồn dữ liệu**. Lab dùng giá được giữ trong RAM và log mỗi lần method đọc chạy. Restart app đặt giá nguồn về 250000 VND. Shopcore thật dùng PostgreSQL và nên cache DTO, không chuyển JPA entity hoặc LAZY proxy qua lớp serialize.

## 2. Mã đầy đủ của app

Tạo các file theo đường dẫn dưới đây trong một thư mục lab, hoặc chạy lệnh trích Markdown ở cuối mục. Cả hai lab dùng đúng bản này.

### `pom.xml`

<!-- lab-file: pom.xml -->
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.1</version>
        <relativePath/>
    </parent>
    <groupId>com.shopcore</groupId>
    <artifactId>redis-cache-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>21</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-cache</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### `src/main/resources/application.properties`

<!-- lab-file: src/main/resources/application.properties -->
```properties
server.address=127.0.0.1
server.port=18085
spring.data.redis.host=${LAB_REDIS_HOST:127.0.0.1}
spring.data.redis.port=${LAB_REDIS_PORT:6379}
spring.data.redis.username=${LAB_REDIS_USER:}
spring.data.redis.password=${LAB_REDIS_PASSWORD:}
spring.data.redis.ssl.enabled=${LAB_REDIS_TLS:false}
spring.data.redis.connect-timeout=2s
spring.data.redis.timeout=2s
lab.cache-enabled=${LAB_CACHE_ENABLED:true}
lab.cache-prefix=${LAB_CACHE_PREFIX:m51:v1:}
lab.cache-ttl=${LAB_CACHE_TTL:60s}
```

### `src/main/java/com/shopcore/redislab/RedisLabApplication.java`

<!-- lab-file: src/main/java/com/shopcore/redislab/RedisLabApplication.java -->
```java
package com.shopcore.redislab;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@EnableCaching
public class RedisLabApplication {
    public static void main(String[] args) {
        SpringApplication.run(RedisLabApplication.class, args);
    }

    @Bean
    CacheManager cacheManager(RedisConnectionFactory connection,
                              @Value("${lab.cache-enabled}") boolean enabled,
                              @Value("${lab.cache-prefix}") String prefix,
                              @Value("${lab.cache-ttl}") Duration ttl) {
        if (!enabled) {
            return new NoOpCacheManager();
        }

        var serializer = new JacksonJsonRedisSerializer<>(ProductList.class);
        var config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .computePrefixWith(cache -> prefix + cache + "::")
                .serializeValuesWith(SerializationPair.fromSerializer(serializer))
                .disableCachingNullValues();
        return RedisCacheManager.builder(connection).cacheDefaults(config).build();
    }

    public record Product(long id, String name, long price) {}
    public record ProductList(List<Product> products) {}
    public record UpdatePrice(Long price) {}
}

@Service
class Catalog {
    private static final Logger log = LoggerFactory.getLogger(Catalog.class);
    private final AtomicLong price = new AtomicLong(250000);

    @Cacheable(cacheNames = "productLists", key = "'all'")
    public RedisLabApplication.ProductList list() {
        log.info("SOURCE_READ: building product list");
        return new RedisLabApplication.ProductList(
                List.of(new RedisLabApplication.Product(42, "Keyboard", price.get())));
    }

    @CacheEvict(cacheNames = "productLists", key = "'all'")
    public void updatePrice(Long newPrice) {
        if (newPrice == null || newPrice <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price must be positive");
        }
        price.set(newPrice);
    }
}

@RestController
class ProductController {
    private final Catalog catalog;

    ProductController(Catalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/products")
    RedisLabApplication.ProductList list() {
        return catalog.list();
    }

    @PutMapping("/products/42/price")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updatePrice(@RequestBody RedisLabApplication.UpdatePrice request) {
        catalog.updatePrice(request.price());
    }
}
```

`RedisConnectionFactory` do Boot tạo từ properties. `CacheManager` trong bài đặt TTL, prefix và kiểu JSON `ProductList` để Spring biết deserialize về đúng kiểu. Sau khi đi qua proxy, `Catalog.list()` chỉ in `SOURCE_READ` lúc thật sự chạy. Source lab chỉ chứa Product 42, nên có đúng một key danh sách `all`. Trong shopcore, nếu có filter, page, size, sort thì từng tổ hợp đã chuẩn hóa cần key riêng. Invalidate toàn bộ cache **danh sách thuộc app đó** là lựa chọn đơn giản để học, hoặc chỉ xóa đúng các danh sách bị ảnh hưởng nếu xác định được.

Trích code tự động từ repo với Python 3. Kết quả nằm trong thư mục tạm riêng và được in ra để bạn nhớ đường dẫn cho hai lab.

```bash
python3 - Notes/M5_Scalability/M5_1_Redis/THUC_HANH_SPRING_BOOT.md <<'PY'
from pathlib import Path
import re, sys, tempfile
text = Path(sys.argv[1]).read_text()
root = Path(tempfile.mkdtemp(prefix="shopcore-redis-lab-"))
for name, code in re.findall(r"<!-- lab-file: (.+?) -->\n```\w+\n(.*?)\n```", text, re.S):
    path = root / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(code + "\n")
print(root)
PY
```

## 3. Kịch bản chạy chung cho cả hai lab

Chạy các lệnh sau trên cùng máy với Spring Boot. Dùng terminal thứ hai để giữ terminal app cho log. Mỗi lần khởi động app cho một lượt thử mới, chọn `LAB_CACHE_PREFIX` mới để cache cũ không che nguồn RAM đã reset. Thay prefix trong các lệnh kiểm Redis cho khớp.

```bash
curl -fsS http://127.0.0.1:18085/products
curl -fsS http://127.0.0.1:18085/products
curl -i -X PUT http://127.0.0.1:18085/products/42/price \
  -H 'Content-Type: application/json' -d '{"price":300000}'
curl -fsS http://127.0.0.1:18085/products
```

| Bước | Kỳ vọng |
|---|---|
| GET đầu | 250000, thấy một dòng `SOURCE_READ`. Redis có key với TTL dương. |
| GET kế trong TTL | 250000, không có thêm `SOURCE_READ`. |
| PUT | HTTP 204. `TTL <key>` trả `-2` nếu chưa có GET nạp lại. |
| GET sau PUT | 300000, có thêm `SOURCE_READ`. Key và TTL được tạo lại. |
| Chờ key hết TTL rồi GET | Vẫn 300000, có thêm `SOURCE_READ`. |
| PUT với giá 0 | HTTP 400. Method lỗi, key đang có không bị evict bởi annotation này. |

Lệnh `TTL` trả `-2` khi key vắng mặt và `-1` khi key tồn tại nhưng không có expiry. Xem thêm [Redis TTL](https://redis.io/docs/latest/commands/ttl/).

## 4. Từ demo sang app thật

- **DB commit trước, invalidate sau commit thành công.** Lab dùng RAM nên method thành công là giá đã đổi. Nếu dùng `@Transactional`, cần điều phối invalidation sau commit hoặc dùng cache manager transaction-aware cho thao tác phù hợp. Có thể gặp cửa sổ trả dữ liệu cũ hoặc xóa cache thất bại sau commit. [Lesson 03](LESSON_03_INVALIDATION_CONSISTENCY.md).
- **Redis không sẵn sàng.** Mẫu dùng hành vi lỗi mặc định của Spring Cache. Muốn fail-open, phải thiết kế cách đọc DB khi cache lỗi, timeout, log/metric và giới hạn tải. Cache miss là không có key. Timeout là chưa có kết quả đáng tin từ Redis. [Lesson 04](LESSON_04_MEASUREMENT_FAILURES.md).
- **Đo trước–sau.** Cùng môi trường và chuỗi request, chạy một lượt `LAB_CACHE_ENABLED=false`, rồi bật cache với prefix mới. Tách cold/warm, ghi p95 và số dòng `SOURCE_READ`. Mẫu RAM nhanh nên kết quả latency có thể xấu hơn khi đi qua cache từ xa. Với shopcore thật, so thêm số query PostgreSQL và hit rate cùng workload. Hai lab khác mạng nên kết quả chỉ dùng để học cách đo, không dùng để xếp hạng nhà cung cấp.

Để tự lấy p95 đơn giản trong từng lượt, chạy đoạn dưới trên máy đang chạy app. Gọi warm-up một lần trước khi lấy mẫu. Dùng một script giống nhau cho lượt tắt cache và lượt bật cache. Với TTL ngắn, kiểm số lần miss để biết mẫu warm có bị lẫn expiry.

```bash
python3 - <<'PY'
from math import ceil
from time import perf_counter
from urllib.request import urlopen

url = "http://127.0.0.1:18085/products"
def get():
    with urlopen(url) as response:
        response.read()

get()
samples = []
for _ in range(30):
    start = perf_counter()
    get()
    samples.append((perf_counter() - start) * 1000)
ordered = sorted(samples)
print(f"n={len(ordered)}, p95={ordered[ceil(0.95 * len(ordered)) - 1]:.2f} ms")
PY
```

Video đối chiếu luồng gọi annotation sau khi đã đọc code mẫu. Dùng properties và serializer của bài cho Boot 4. [Spring Boot và Spring Data Redis as Cache · Java Techie](https://www.youtube.com/watch?v=vpe4aDu5ixI).
