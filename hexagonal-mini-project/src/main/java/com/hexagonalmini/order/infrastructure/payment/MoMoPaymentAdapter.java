package com.hexagonalmini.order.infrastructure.payment;

import com.hexagonalmini.order.application.PaymentPort;
import java.util.UUID;

public final class MoMoPaymentAdapter implements PaymentPort {
    @Override
    public String pay(long amountVnd) {
        return "mock-momo-" + UUID.randomUUID();
    }
}
