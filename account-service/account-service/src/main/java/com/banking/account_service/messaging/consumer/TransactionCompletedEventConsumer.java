package com.banking.account_service.messaging.consumer;
/*

Transaction Service publish Events so have to Consume
 */

import com.banking.account_service.messaging.events.TransactionCompletedEvent;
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
public class TransactionCompletedEventConsumer {

    private final AccountService accountService;
    /**
     * Consume transaction completed event from kafka
     */
        @KafkaListener(topics = "transaction.completed")
        public void consumeTransactionCompleted(@Header(KafkaHeaders.RECEIVED_KEY) String key, @Payload TransactionCompletedEvent transactionCompletedEvent) {

          try {
              log.info("Received transaction completed event : {}", transactionCompletedEvent.accountNumber());
              //Receiver side so credit balance
              accountService.creditBalance(transactionCompletedEvent.accountNumber(), transactionCompletedEvent.amount());
              log.info("Transaction credit balance successfully : {}", transactionCompletedEvent.amount());
          }
          catch (Exception e) {

              log.error("Error while processing transaction completed event {}", e.getMessage());
          }


        }






}
