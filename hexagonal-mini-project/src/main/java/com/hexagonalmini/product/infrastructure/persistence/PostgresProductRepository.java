package com.hexagonalmini.product.infrastructure.persistence;

import com.hexagonalmini.product.application.ProductRepositoryPort;
import com.hexagonalmini.product.domain.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;

public final class PostgresProductRepository implements ProductRepositoryPort {
    private final SpringDataProductRepository jpa;

    public PostgresProductRepository(SpringDataProductRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = toEntity(product);
        return toDomain(jpa.save(entity));
    }

    @Override
    public Optional<Product> findById(long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return jpa.findAll(Sort.by("id")).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean deleteById(long id) {
        return jpa.deleteProduct(id) > 0;
    }

    private ProductEntity toEntity(Product product) {
        return new ProductEntity(product.getId(), product.getName(), product.getPrice());
    }

    private Product toDomain(ProductEntity entity) {
        return new Product(entity.getId(), entity.getName(), entity.getPrice());
    }
}
