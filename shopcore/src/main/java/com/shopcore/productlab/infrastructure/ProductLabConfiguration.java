package com.shopcore.productlab.infrastructure;

import com.shopcore.productlab.application.ProductRepositoryPort;
import com.shopcore.productlab.application.ProductService;
import com.shopcorelab.product.persistence.PostgresProductRepository;
import com.shopcorelab.product.persistence.ProductEntity;
import com.shopcorelab.product.persistence.SpringDataProductRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration(proxyBeanMethods = false)
@Profile("hexagonal-lab")
@EntityScan(basePackageClasses = ProductEntity.class)
@EnableJpaRepositories(basePackageClasses = SpringDataProductRepository.class)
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
