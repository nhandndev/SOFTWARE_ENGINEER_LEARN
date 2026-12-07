package com.shopcore.orderlab.infrastructure.payment;

import com.shopcore.orderlab.application.PaymentPort;
import java.util.UUID;

public final class VNPayPaymentAdapter implements PaymentPort {
    @Override
    public String pay(long amountVnd) {
        return "mock-vnpay-" + UUID.randomUUID();
    }
}
