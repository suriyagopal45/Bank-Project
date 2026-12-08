package com.banking.notificationService.messaging.events;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record PaymentSuccessEvent(String paymentId,
                                  String accountNumber,
                                  BigDecimal amount,
                                  String razorpayPaymentId) {
}
