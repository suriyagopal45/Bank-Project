package com.banking.fraudDetectionService.messaging.events;

public record TransactionCleanEvent(String transactionId,
                                    Boolean isFraud,
                                    String reason) {
}
