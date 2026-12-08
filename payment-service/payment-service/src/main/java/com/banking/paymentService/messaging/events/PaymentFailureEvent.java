package com.banking.paymentService.messaging.events;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record PaymentFailureEvent(
        String paymentId,
        String accountNumber,
        BigDecimal amount,
        String reason
) {
}
