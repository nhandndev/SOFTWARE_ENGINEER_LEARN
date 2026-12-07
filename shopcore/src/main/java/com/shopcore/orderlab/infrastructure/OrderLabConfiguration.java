package com.shopcore.orderlab.infrastructure;

import com.shopcore.orderlab.application.OrderService;
import com.shopcore.orderlab.application.PaymentPort;
import com.shopcore.orderlab.infrastructure.payment.MoMoPaymentAdapter;
import com.shopcore.orderlab.infrastructure.payment.VNPayPaymentAdapter;
import com.shopcore.productlab.application.ProductRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("hexagonal-lab")
class OrderLabConfiguration {
    @Bean
    PaymentPort labPayment(@Value("${shopcore.lab.payment-provider}") String provider) {
        return switch (provider) {
            case "momo" -> new MoMoPaymentAdapter();
            case "vnpay" -> new VNPayPaymentAdapter();
            default -> throw new IllegalArgumentException(
                    "shopcore.lab.payment-provider must be momo or vnpay");
        };
    }

    @Bean
    OrderService orderLabService(ProductRepositoryPort products, PaymentPort payment) {
        return new OrderService(products, payment);
    }
}
