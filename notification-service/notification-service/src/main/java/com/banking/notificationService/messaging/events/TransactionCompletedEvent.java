package com.banking.notificationService.messaging.events;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record TransactionCompletedEvent(String transactionId,
                                        String senderAccountNUmber,
                                        String receiverAccountNumber,
                                        BigDecimal amount,
                                        String reason) {
}
