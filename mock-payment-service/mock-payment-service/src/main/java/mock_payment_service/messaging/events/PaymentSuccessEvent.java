package mock_payment_service.messaging.events;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record PaymentSuccessEvent(Long paymentId,
                                  String accountNumber,
                                  BigDecimal amount
                                 ) {
}
