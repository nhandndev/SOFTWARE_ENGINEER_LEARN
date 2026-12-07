package com.hexagonalmini.order.application;

import com.hexagonalmini.product.application.ProductRepositoryPort;
import com.hexagonalmini.product.domain.Product;
import java.util.Optional;

public final class OrderService {
    private final ProductRepositoryPort products;
    private final PaymentPort payment;

    public OrderService(ProductRepositoryPort products, PaymentPort payment) {
        this.products = products;
        this.payment = payment;
    }

    public Optional<CheckoutResult> checkout(Long productId, Integer quantity) {
        if (productId == null || productId <= 0 || quantity == null || quantity <= 0) {
            throw new InvalidOrder("Product ID and quantity must be positive");
        }

        return products.findById(productId)
                .map(product -> payFor(product, quantity));
    }

    private CheckoutResult payFor(Product product, int quantity) {
        long totalVnd;
        try {
            totalVnd = Math.multiplyExact(product.getPrice(), quantity);
        } catch (ArithmeticException ex) {
            throw new InvalidOrder("Order total is too large");
        }

        String reference = payment.pay(totalVnd);
        return new CheckoutResult(product.getId(), quantity, totalVnd, reference);
    }

    public record CheckoutResult(long productId, int quantity, long totalVnd, String paymentReference) {
    }

    public static final class InvalidOrder extends IllegalArgumentException {
        public InvalidOrder(String message) {
            super(message);
        }
    }
}
