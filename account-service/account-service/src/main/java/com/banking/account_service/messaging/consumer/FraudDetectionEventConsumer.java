package com.banking.account_service.messaging.consumer;

import com.banking.account_service.messaging.events.FraudDetectionEvent;
import com.banking.account_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class FraudDetectionEventConsumer {

    private final AccountService accountService;


    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetectionEventConsumer(@Header(KafkaHeaders.RECEIVED_KEY) String key, @Payload FraudDetectionEvent event)
    {
        try {
            log.info("Fraud Detection Event Received for {}",event.accountNumber());

            accountService.blockAccount(event.accountNumber());

            log.info("Successfully Blocked the account from Events");

        }
        catch (Exception e)
        {
            log.error("Error while processing blocking the account {}", e.getMessage());
        }
    }
}
