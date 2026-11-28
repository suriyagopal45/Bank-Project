package com.banking.account_service.messaging.events;

/**
 * Kafka Event Contract
 * @param accountNumber
 */
public record FraudDetectionEvent(String accountNumber) {
}
