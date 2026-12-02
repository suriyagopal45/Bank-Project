package com.banking.transactionservice.messaging.events;

import java.math.BigDecimal;

public record TransactionOTPEvent(String transactionId, String accountNumber,
                                  String reason,
                                  String OTP,
                                  BigDecimal amount) {
}
