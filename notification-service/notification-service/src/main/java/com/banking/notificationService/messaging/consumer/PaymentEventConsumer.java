package com.banking.notificationService.messaging.consumer;

import com.banking.notificationService.messaging.events.PaymentFailureEvent;
import com.banking.notificationService.messaging.events.PaymentSuccessEvent;
import com.banking.notificationService.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

//CONSUMING EVENTS FROM PAYMENT SERVICE
@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final NotificationService notificationService;


    @KafkaListener(topics = "payment-completed")
    public void consumePaymentSuccessEvent(@Header String key,
                                           @Payload PaymentSuccessEvent paymentSuccessEvent) {

        try {

            notificationService.sendAlert(paymentSuccessEvent.accountNumber()
            ,"PAYMENT SUCCESSFUL",
                    String.format("Payment successful for account number %s " +
                            "Amount %s" +
                            "Razorpay ID is %s ",
                            paymentSuccessEvent.accountNumber(),
                            paymentSuccessEvent.amount(),
                            paymentSuccessEvent.razorpayPaymentId())
                    );

            log.info("Consuming Payment Success event in Notification Service for account number {}",paymentSuccessEvent.accountNumber());
        } catch (Exception e) {
            log.error("Error Consuming Payment Success event in Notification Service for account number {} {}",
                    paymentSuccessEvent.accountNumber(),e.getMessage());
        }
    }




    //Consuming payment failure

    @KafkaListener(topics = "payment-failed")
    public void consumePaymentFailureEvent(@Header String key,
                                           @Payload PaymentFailureEvent paymentFailureEvent) {

        try {

            notificationService.sendAlert(paymentFailureEvent.accountNumber()
                    ,"PAYMENT FAILED",
                    String.format("Payment failed for account number %s " +
                                    "Amount %s" +
                                    "Reason %s ",
                            paymentFailureEvent.accountNumber(),
                            paymentFailureEvent.amount(),
                            paymentFailureEvent.reason())
            );

            log.info("Consuming Payment Failure event in Notification Service for account number {}",paymentFailureEvent.accountNumber());
        } catch (Exception e) {
            log.error("Error Consuming Payment Failure event in Notification Service for account number {} {}",
                    paymentFailureEvent.accountNumber(),e.getMessage());
        }
    }

}
