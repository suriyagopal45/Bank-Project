package com.banking.transactionservice.messaging.events;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record RefundEventOrFraudDetectedEvent(String transactionId,
                          String senderAccountNumber,
                          BigDecimal amount,
                          String reason) {
}
