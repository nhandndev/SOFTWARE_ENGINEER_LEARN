package com.hexagonalmini.product.application;

import com.hexagonalmini.product.domain.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(long id);
    List<Product> findAll();
    boolean deleteById(long id);
}
