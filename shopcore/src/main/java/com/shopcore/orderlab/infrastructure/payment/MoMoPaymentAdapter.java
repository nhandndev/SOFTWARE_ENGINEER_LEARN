package com.shopcore.orderlab.infrastructure.payment;

import com.shopcore.orderlab.application.PaymentPort;
import java.util.UUID;

public final class MoMoPaymentAdapter implements PaymentPort {
    @Override
    public String pay(long amountVnd) {
        return "mock-momo-" + UUID.randomUUID();
    }
}
