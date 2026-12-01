package com.banking.fraudDetectionService.messaging.events;

import java.math.BigDecimal;

public record VerificationRequiredEvent(String transactionId,
                                String accountNumber,
                                BigDecimal amount,
                                String reason) {
}
