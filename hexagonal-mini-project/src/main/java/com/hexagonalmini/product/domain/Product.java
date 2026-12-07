package com.hexagonalmini.product.domain;

public final class Product {
    private final Long id;
    private final String name;
    private final long price;

    public Product(Long id, String name, Long price) {
        if (name == null || name.isBlank() || name.strip().length() > 100) {
            throw new InvalidProduct("Name must contain 1 to 100 characters");
        }
        if (price == null || price <= 0) {
            throw new InvalidProduct("Price must be greater than zero");
        }
        this.id = id;
        this.name = name.strip();
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    public static final class InvalidProduct extends IllegalArgumentException {
        public InvalidProduct(String message) {
            super(message);
        }
    }
}
