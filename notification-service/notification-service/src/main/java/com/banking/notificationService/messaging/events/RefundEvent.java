package com.banking.notificationService.messaging.events;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record RefundEvent(String transactionId,
                          String senderAccountNumber,
                          BigDecimal amount,
                          String reason) {
}
