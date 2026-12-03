package com.banking.transactionservice.messaging.consumer;

import com.banking.transactionservice.messaging.events.TransactionCleanEvent;
import com.banking.transactionservice.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

/**
 * If there is no fraud like velocity check and Ninety percentage balance going to deduct
 * consider that as clean transaction no need to verify that
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FraudCheckCleanEventConsumer {

    private final TransactionService transactionService;


    @KafkaListener(topics = "fraud.check.clean")
    public void consumeFraudCheckCleanEvent(@Header(KafkaHeaders.RECEIVED_KEY) String key,
                                            @Payload TransactionCleanEvent transactionCleanEvent)
    {
        try {

            //if clean means directly calls the complete transaction

            log.info("Transaction clean event received : {}", transactionCleanEvent);
            transactionService.performCleanTransaction(transactionCleanEvent.transactionId());



        }
        catch (Exception e)
        {
            log.error("Error occurred while performing clean transaction {}",transactionCleanEvent,e);


        }


    }


}
