package com.banking.fraudDetectionService.service;

import com.banking.fraudDetectionService.clients.AccountServiceClient;
import com.banking.fraudDetectionService.messaging.events.TransactionCleanEvent;
import com.banking.fraudDetectionService.messaging.events.TransactionInitiatedEvent;
import com.banking.fraudDetectionService.messaging.events.VerificationRequiredEvent;
import com.banking.fraudDetectionService.model.FraudCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class FraudDetectionService {

    private final AccountServiceClient accountServiceClient;

    private static final String VERIFICATION_REQUIRED_TOPIC = "verificaton.required";
    private static final String FRAUD_CHECK_CLEAN_RESULT_TOPIC = "fraud.check.clean";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final RedisTemplate<String, Integer> redisTemplate;

    //for velocity check
    @Value("${fraud.max-transactions-per-minute}")
    private int maxTransactionsPerMinutes;

    //for balance check
    @Value("${fraud.max-balance-percentage}")
    private BigDecimal maxBalancepercentage;


    public void checkTransaction(TransactionInitiatedEvent transactionInitiatedEvent) {

        String accountNumber = transactionInitiatedEvent.senderAccountNumber();
        BigDecimal amount = transactionInitiatedEvent.amount();
        String transactionId = transactionInitiatedEvent.transactionId();

        //Fetch real balance from account
        BigDecimal senderBalance =
                accountServiceClient.getBalance(transactionInitiatedEvent.senderAccountNumber());

        log.info("Checking Transaction Id :{} Balance:{} accountNumber:{}  ",
                transactionId, senderBalance,accountNumber);


        FraudCheckResult result = performFraudCheck(accountNumber,amount, senderBalance);

        if(result.isFraud())
        {
            log.info("Suspicious Activity Detected account:{}" +
                    "Reason: {} -->Requesting OTP Verification ",accountNumber,result.getMessage());

            VerificationRequiredEvent verificationEvent = new VerificationRequiredEvent(
                    transactionId,
                    accountNumber,
                    amount,
                    result.getMessage()
            );

            /**
             * publish event to consume by transaction service to verify the otp because isFraud
             * again transaction event consume this event for verification of OTP
             * VERIFICATION_REQUIRED_TOPICS
             *
             */
            log.info("Verification Required publish an event ");
            kafkaTemplate.send(VERIFICATION_REQUIRED_TOPIC, transactionId,verificationEvent);
        }
        else {

            //Proceed with an Transaction
             log.info("No Suspicious Activity Detected account:{}" +
                     "Proceed with an Transaction",accountNumber);

            TransactionCleanEvent  transactionCleanEvent = new TransactionCleanEvent(
                    transactionId,false,"Clean Transaction"
            );

            kafkaTemplate.send(FRAUD_CHECK_CLEAN_RESULT_TOPIC,transactionId,transactionCleanEvent);

            //consume this event in transaction to initiate a transaction
            log.info("Transaction clean event published ");

        }


    }

    private FraudCheckResult performFraudCheck(String accountNumber, BigDecimal amount, BigDecimal senderBalance) {
        log.info("Performing Fraud Check for accountNumber: {}",accountNumber);
        // 2 patterns to verify the OTP

        /**
         * 1) Velocity Check under 60 seconds more than 5 transactions initiated
         * 2) 90% of user's balance is transfered
         * Requires OTP To
         */


        //Pattern 1 Velocity Check

        if(velocityExceeded(accountNumber))
        {
            return new FraudCheckResult(true,"Got suspicious by Velocity Check too many request under 60 seconds");
        }

        if(senderBalance.compareTo(BigDecimal.ZERO)>0 && isNinetyPercentageOfMoneyDeducted(senderBalance,amount))
        {
            return new FraudCheckResult(true,"Got suspicious by Balance Check 90% of money is going to transfer Need OTP Verification ");

        }


        return new FraudCheckResult(false,"clean transaction");
    }

    /**
     *
     * Just Check the sender balance is lesser than 90 percentage of his balance
     * @param senderBalance
     * @param amount
     * @return
     */
    private boolean isNinetyPercentageOfMoneyDeducted(BigDecimal senderBalance, BigDecimal amount) {

        BigDecimal maxAllowed = senderBalance.multiply(maxBalancepercentage);

        log.info("Sender Balance :{} and MaxAllowed {}",senderBalance,maxAllowed);

        return maxAllowed.compareTo(amount) > 0;
    }

    private boolean velocityExceeded(String accountNumber) {
        /**
         * Use Redis to store key value
         */

        String key = accountNumber;
        Long count = redisTemplate.opsForValue().increment(key);

        if(count!=null && count==1)
        {
            redisTemplate.expire(key, Duration.ofSeconds(60));
        }

        log.info("velocity Check account number :{} and count:{} under 60 seconds",
                accountNumber,count);

        return count!=null && count>maxTransactionsPerMinutes;
    }
}
