package com.banking.notificationService.messaging.consumer;

import com.banking.notificationService.messaging.events.RefundEvent;
import com.banking.notificationService.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RefundEventConsumer {

    private final NotificationService notificationService;


    @KafkaListener(topics = "transaction.refunded")
    public void consumeRefundEvent(@Header String key,@Payload RefundEvent refundEvent) {


        try {
            notificationService.sendAlert(refundEvent.senderAccountNumber(),
                    "REFUND PROCESSING",
                    String.format("Your Transaction of %s was cancelled" +
                            "Reason %s " +
                            "Refund processing for %s",
                            refundEvent.amount(),refundEvent.reason(),refundEvent.amount()));

            log.info("Consuming Refund event consuming in Notification Service for id{}",refundEvent.transactionId());

        } catch (Exception e) {
            log.error("Error consuming Refund event consuming in Notification Service for id{} {}",
                    refundEvent.transactionId(),e.getMessage());
        }


    }
}
