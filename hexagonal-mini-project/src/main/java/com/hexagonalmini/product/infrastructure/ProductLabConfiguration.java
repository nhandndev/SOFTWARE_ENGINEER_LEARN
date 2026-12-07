package com.hexagonalmini.product.infrastructure;

import com.hexagonalmini.product.application.ProductRepositoryPort;
import com.hexagonalmini.product.application.ProductService;
import com.hexagonalmini.product.infrastructure.persistence.PostgresProductRepository;
import com.hexagonalmini.product.infrastructure.persistence.SpringDataProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ProductLabConfiguration {
    @Bean
    ProductRepositoryPort productLabRepository(SpringDataProductRepository jpa) {
        return new PostgresProductRepository(jpa);
    }

    @Bean
    ProductService productLabService(ProductRepositoryPort repository) {
        return new ProductService(repository);
    }
}
