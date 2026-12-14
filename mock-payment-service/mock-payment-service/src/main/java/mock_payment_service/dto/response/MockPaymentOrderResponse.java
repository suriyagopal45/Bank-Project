package mock_payment_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MockPaymentOrderResponse {

    private Long paymentId;


    private BigDecimal amount;

    private String currency;

    private String paymentStatus;

    private String razorpayKeyId;



}
