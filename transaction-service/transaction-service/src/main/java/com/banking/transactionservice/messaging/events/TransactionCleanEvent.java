package com.banking.transactionservice.messaging.events;

public record TransactionCleanEvent(String transactionId,
                                    Boolean isFraud,
                                    String reason) {
}
