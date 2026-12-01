package com.banking.transactionservice.messaging.consumer;

import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.enums.TransactionStatus;
import com.banking.transactionservice.messaging.events.TransactionInitiatedEvent;
import com.banking.transactionservice.messaging.events.VerificationRequiredEvent;
import com.banking.transactionservice.repository.TransactionRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationRequiredEventConsumer {

    private final TransactionRepo transactionRepo;

    @KafkaListener(topics = "verificaton.required",groupId = "transaction.service")
    public void verifyTransaction(VerificationRequiredEvent verificationRequiredEvent) {

        try {


            String transactionId = verificationRequiredEvent.transactionId();
            String accountNumber = verificationRequiredEvent.accountNumber();
            String reason = verificationRequiredEvent.reason();

            log.info("Consuming the verification transaction from transaction service" +
                            "for transactionId {} and accountNumber {} and reason {}", transactionId, accountNumber, reason
                    );

            Transaction transaction = transactionRepo.findById(transactionId)
                    .orElseThrow(()-> new RuntimeException("transaction not found"));

            if(transaction.getTransactionStatus()!= TransactionStatus.PROCESSING){
                log.warn("The transaction status is not processing  " + transaction.getTransactionStatus());
                return;
            }

            String otp = String.format("%06d",Math.random(100000));



        }
        catch (Exception e) {
            e.printStackTrace();
        }

    }
}
