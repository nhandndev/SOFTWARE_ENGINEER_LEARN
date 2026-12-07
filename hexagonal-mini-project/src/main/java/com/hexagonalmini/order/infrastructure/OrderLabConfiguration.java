package com.hexagonalmini.order.infrastructure;

import com.hexagonalmini.order.application.OrderService;
import com.hexagonalmini.order.application.PaymentPort;
import com.hexagonalmini.order.infrastructure.payment.MoMoPaymentAdapter;
import com.hexagonalmini.order.infrastructure.payment.VNPayPaymentAdapter;
import com.hexagonalmini.product.application.ProductRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OrderLabConfiguration {
    @Bean
    PaymentPort labPayment(@Value("${hexagonal.payment-provider}") String provider) {
        return switch (provider) {
            case "momo" -> new MoMoPaymentAdapter();
            case "vnpay" -> new VNPayPaymentAdapter();
            default -> throw new IllegalArgumentException(
                    "hexagonal.payment-provider must be momo or vnpay");
        };
    }

    @Bean
    OrderService orderLabService(ProductRepositoryPort products, PaymentPort payment) {
        return new OrderService(products, payment);
    }
}
