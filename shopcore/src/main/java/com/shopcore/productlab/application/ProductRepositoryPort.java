package com.shopcore.productlab.application;

import com.shopcore.productlab.domain.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(long id);
    List<Product> findAll();
    boolean deleteById(long id);
}
