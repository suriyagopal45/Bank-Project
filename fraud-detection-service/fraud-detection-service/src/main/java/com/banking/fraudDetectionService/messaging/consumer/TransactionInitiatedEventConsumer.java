package com.banking.fraudDetectionService.messaging.consumer;

import com.banking.fraudDetectionService.messaging.events.TransactionInitiatedEvent;
import com.banking.fraudDetectionService.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionInitiatedEventConsumer {


    private final FraudDetectionService fraudDetectionService;

    /**
     * Listens to Transaction Initiated Event published from Transaction Event
     * Every Transaction goes to fraud check before completing
     * @param transactionInitiatedEvent
     */

    @KafkaListener(topics = "transaction.initiated",groupId = "fraud-detection-group")
    public void consumeTransactionInitiatedEvent(TransactionInitiatedEvent transactionInitiatedEvent)
    {
        log.info("Received TransactionInitiatedEvent for Fraud Check {}",
                transactionInitiatedEvent.transactionId());

        try {
            fraudDetectionService.checkTransaction(transactionInitiatedEvent);

        }
        catch (Exception e) {
            log.error("Error while processing transaction initiated event",e);
        }






    }

}
