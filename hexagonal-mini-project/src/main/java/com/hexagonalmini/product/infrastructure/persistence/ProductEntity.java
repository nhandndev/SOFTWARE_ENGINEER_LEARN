package com.hexagonalmini.product.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hexagonal_products")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private long price;

    protected ProductEntity() {
    }

    ProductEntity(Long id, String name, long price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    long getPrice() {
        return price;
    }
}
