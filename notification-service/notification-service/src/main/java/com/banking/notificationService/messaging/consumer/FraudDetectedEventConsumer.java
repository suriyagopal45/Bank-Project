package com.banking.notificationService.messaging.consumer;

import com.banking.notificationService.messaging.events.FraudDetectedEvent;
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
public class FraudDetectedEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetectedEvent(@Header String key,
                                          @Payload FraudDetectedEvent fraudDetectedEvent)
    {
        try {
            String accountNumber = fraudDetectedEvent.accountNumber();

            log.info("Consuming fraud detected event in Notification Service ");

            notificationService.sendAlert(accountNumber,
                  " SUSPICIOUS ACTIVITY DETECTED",
          String.format("Your account has been blocked ." +
                            "Reason : Fraud Activity Detected" +
                  "Please contact your bank immediately "));

        }
        catch (Exception e) {
            log.error("Error consuming fraud detected event in Notification Service {}",e.getMessage());
        }


    }


}
