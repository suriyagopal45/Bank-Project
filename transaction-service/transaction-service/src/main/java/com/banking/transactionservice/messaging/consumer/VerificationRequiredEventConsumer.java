package com.banking.transactionservice.messaging.consumer;

import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.enums.TransactionStatus;
import com.banking.transactionservice.messaging.events.TransactionInitiatedEvent;
import com.banking.transactionservice.messaging.events.VerificationRequiredEvent;
import com.banking.transactionservice.repository.TransactionRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * From Fraud Detection Service consume the event
 * Generate OTP and save to Redis
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationRequiredEventConsumer {

    private final TransactionRepo transactionRepo;
    private final SecureRandom random = new SecureRandom();
//    private final RedisTemplate<String,String> redisTemplate;
    private static final long otpExpiry = 5;
    private final StringRedisTemplate stringRedisTemplate;
    private final KafkaTemplate<String,Object> kafkaTemplate;
    private final String TRANSACTION_OTP_GENERATED_TOPIC = "transaction.otp.generated";

    @KafkaListener(topics = "verificaton.required",groupId = "transaction.service")
    public void verifyTransaction(VerificationRequiredEvent verificationRequiredEvent) {

        try {
            String transactionId = verificationRequiredEvent.transactionId();
            String accountNumber = verificationRequiredEvent.accountNumber();
            String reason = verificationRequiredEvent.reason();
            BigDecimal amount  = verificationRequiredEvent.amount();

            log.info("Consuming the verification transaction from transaction service" +
                            "for transactionId {} and accountNumber {} and reason {}", transactionId, accountNumber, reason
                    );


            Transaction transaction = transactionRepo.findById(transactionId)
                    .orElseThrow(()-> new RuntimeException("transaction not found"));

            if(transaction.getTransactionStatus()!= TransactionStatus.PROCESSING){
                log.warn("The transaction status is not processing  " + transaction.getTransactionStatus());
                return;
            }

            //generate a 6 digit otp

            int number = random.nextInt(1000000);
            String otp = String.format("%06d",number);

            //store otp in redis expires in 5 minutes

            String otpKey = "verification:otp"+transactionId;
            stringRedisTemplate.opsForValue().set(otpKey, otp, Duration.ofMinutes(otpExpiry));

            //after generating otp change the status to pendingVerification

            transaction.setTransactionStatus(TransactionStatus.PENDING_VERIFY);
            transactionRepo.save(transaction);

            log.info("OTP generated for transaction ID {} account number {} reason {}", transactionId, accountNumber, reason);

            //notify to user
            /**
             * Publish an event to Notification Service to send TransactionOTPEvent;
             */

            TransactionInitiatedEvent otpEvent =  new TransactionInitiatedEvent(transactionId,accountNumber,otpKey,amount,reason);

            kafkaTemplate.send(TRANSACTION_OTP_GENERATED_TOPIC,transactionId,otpEvent);
            //this event consume by notification service


        }
        catch (Exception e) {
          log.error("Error occurred when consuming the verification transaction from transaction service", e);

        }

    }
}
