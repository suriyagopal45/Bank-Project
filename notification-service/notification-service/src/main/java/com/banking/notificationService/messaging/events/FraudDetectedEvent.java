package com.banking.notificationService.messaging.events;

/**
 * Kafka Event Contract
 * @param accountNumber
 */
public record FraudDetectedEvent(String accountNumber) {
}
