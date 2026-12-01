package com.banking.transactionservice.messaging.events;

import java.math.BigDecimal;

public record VerificationRequiredEvent(String transactionId,
                                        String accountNumber,
                                        BigDecimal amount,
                                        String reason) {
}
