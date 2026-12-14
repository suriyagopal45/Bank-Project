package mock_payment_service.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mock_payment_service.dto.request.MockCreatePaymentRequest;
import mock_payment_service.dto.request.MockWebHookRequest;
import mock_payment_service.dto.response.MockPaymentOrderResponse;
import mock_payment_service.entity.MockPayment;
import mock_payment_service.enums.MockPaymentStatus;
import mock_payment_service.mapper.MockPaymentMapper;
import mock_payment_service.messaging.events.PaymentFailureEvent;
import mock_payment_service.messaging.events.PaymentSuccessEvent;
import mock_payment_service.repository.MockPaymentRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class MockPaymentService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String PAYMENT_COMPLETED_TOPIC = "payment-completed";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed";

    private final MockPaymentRepository mockPaymentRepository;
    public MockPaymentOrderResponse createOrder(MockCreatePaymentRequest request) {

        log.info("Received request createOrder for {} amount {} ", request.getAccountNumber(),
                request.getAmount());

        MockPayment payment = MockPaymentMapper.mapToPaymentFromOrder(request);

        MockPayment savedPayment = mockPaymentRepository.save(payment);

        return MockPaymentMapper.mapToPaymentOrderResponse(savedPayment);


    }

    public void handleWebHook(MockWebHookRequest mockWebHookRequest) {
        log.info("Received Razorpay Webhook ");

        MockPayment payment = mockPaymentRepository.findById(mockWebHookRequest.getPaymentId())
                .orElseThrow(()-> new RuntimeException("Payment not found"));




        if("payment.captured".equals(mockWebHookRequest.getEvent())){
            log.info("Payment success ");
            handlePaymentSuccess(mockWebHookRequest.getPaymentId(),payment);

        }
        else if("payment.failed".equals(mockWebHookRequest.getEvent()))
        {
            log.warn("Payment failed ");
            handlePaymentFailure(mockWebHookRequest.getPaymentId(),payment);
        }

    }

    private void handlePaymentFailure(@NotNull(message = "Payment ID is required") Long paymentId,MockPayment payment) {
        try {
            payment.setPaymentStatus(MockPaymentStatus.FAILED);
            payment.setFailureReason("Payment failed via Razorpay");

            mockPaymentRepository.save(payment);

            PaymentFailureEvent event = PaymentFailureEvent
                    .builder()
                    .paymentId(payment.getId())
                    .accountNumber(payment.getAccountNumber())
                    .amount(payment.getAmount())
                    .reason(payment.getFailureReason()).build();

            kafkaTemplate.send(PAYMENT_FAILED_TOPIC,payment.getId().toString(),event);

        } catch (Exception e) {
            log.info("Error handling payment failure {}",e.getMessage());
        }

    }

    private void handlePaymentSuccess(@NotNull(message = "Payment ID is required") Long paymentId,MockPayment payment) {

try {

    payment.setPaymentStatus(MockPaymentStatus.COMPLETED);
    mockPaymentRepository.save(payment);


    PaymentSuccessEvent event = PaymentSuccessEvent
            .builder()
            .paymentId(payment.getId())
            .accountNumber(payment.getAccountNumber())
            .amount(payment.getAmount())
           .build();

    kafkaTemplate.send(PAYMENT_COMPLETED_TOPIC,payment.getId().toString(),event);



}
catch (Exception e) {
    log.info("Error handling payment success {}",e.getMessage());
}

    }


}
