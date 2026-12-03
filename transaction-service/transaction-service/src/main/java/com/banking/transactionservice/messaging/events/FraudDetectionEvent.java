package com.banking.transactionservice.messaging.events;

/**
 * Kafka Event Contract
 * @param accountNumber
 */
public record FraudDetectionEvent(String accountNumber) {
}
