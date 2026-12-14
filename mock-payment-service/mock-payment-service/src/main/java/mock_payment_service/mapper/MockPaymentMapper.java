package mock_payment_service.mapper;

import mock_payment_service.dto.request.MockCreatePaymentRequest;
import mock_payment_service.dto.response.MockPaymentOrderResponse;
import mock_payment_service.entity.MockPayment;
import mock_payment_service.enums.MockPaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class MockPaymentMapper {

    public static MockPayment mapToPaymentFromOrder(MockCreatePaymentRequest request)
    {
        return MockPayment.builder()
                .accountNumber(request.getAccountNumber())
                .amount(request.getAmount())
                .currency("USD/INR")
                .paymentStatus(MockPaymentStatus.CREATED)
                .description(request.getDescription())
                .build();
    }


    public static MockPaymentOrderResponse mapToPaymentOrderResponse(MockPayment payment)
    {
        return MockPaymentOrderResponse.builder()
                .paymentId(payment.getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentStatus("CREATED")
                .build();
    }


}
