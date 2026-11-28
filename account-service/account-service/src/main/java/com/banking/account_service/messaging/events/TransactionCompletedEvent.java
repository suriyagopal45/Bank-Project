package com.banking.account_service.messaging.events;

import java.math.BigDecimal;

/**
 * Kafka Transaction Completed Event Contract
 * @param accountNumber
 * @param amount
 */
public record TransactionCompletedEvent(String accountNumber, BigDecimal amount) {}
