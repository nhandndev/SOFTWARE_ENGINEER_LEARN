package com.hexagonalmini.product.application;

import com.hexagonalmini.product.domain.Product;
import java.util.List;
import java.util.Optional;

public final class ProductService {
    private final ProductRepositoryPort repository;

    public ProductService(ProductRepositoryPort repository) {
        this.repository = repository;
    }

    public Product create(String name, Long price) {
        return repository.save(new Product(null, name, price));
    }

    public Optional<Product> findById(long id) {
        return repository.findById(id);
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Optional<Product> update(long id, String name, Long price) {
        return repository.findById(id)
                .map(existing -> repository.save(new Product(existing.getId(), name, price)));
    }

    public boolean delete(long id) {
        return repository.deleteById(id);
    }
}
