package com.banking.notificationService.messaging.consumer;

import com.banking.notificationService.messaging.events.TransactionCompletedEvent;
import com.banking.notificationService.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionCompletedConsumer {


private final NotificationService notificationService;

    @KafkaListener(topics = "transaction.completed")
    public void consumeTransactionCompletedEvent(
            @Header String key,
            @Payload TransactionCompletedEvent transactionCompletedEvent) {

        try {
            String senderAccountNumber = transactionCompletedEvent.senderAccountNUmber();
            String receiverAccountNumber =  transactionCompletedEvent.receiverAccountNumber();
            BigDecimal amount = transactionCompletedEvent.amount();

            log.info("Notification sent to sender debit alert  ");

            //debit alert
            notificationService.sendAlert(
                    senderAccountNumber,"DEBIT ALERT",
                    String.format("%s is debited from %s to %s",
                            amount,senderAccountNumber,receiverAccountNumber)
            );


            //credit alert

            log.info("Notification sent to receiver credit alert  ");

            notificationService.sendAlert(
                    receiverAccountNumber,"CREDIT ALERT",
                    String.format("%s is credited to %s from %s",
                            amount,receiverAccountNumber,senderAccountNumber)
            );



        } catch (Exception e) {
           log.error("Error occurred while consuming transaction completed event {}",e.getMessage());
        }


    }
}
