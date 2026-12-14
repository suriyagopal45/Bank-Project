package com.banking.transactionservice.service.impl;

import com.banking.transactionservice.clients.AccountServiceClient;
import com.banking.transactionservice.dto.request.TransactionRequest;
import com.banking.transactionservice.dto.response.TransactionResponse;
import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.enums.TransactionStatus;
import com.banking.transactionservice.enums.TransactionType;
import com.banking.transactionservice.mapper.TransactionMapper;
import com.banking.transactionservice.messaging.events.FraudDetectedEvent;
import com.banking.transactionservice.messaging.events.RefundEvent;
import com.banking.transactionservice.messaging.events.TransactionCompletedEvent;
import com.banking.transactionservice.messaging.events.TransactionInitiatedEvent;
import com.banking.transactionservice.repository.TransactionRepo;
import com.banking.transactionservice.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * kafka topics call produce events
 *
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private static final String TRANSACTION_INITIATED_TOPIC="transaction.initiated";
    private static final String TRANSACTION_COMPLETED_TOPIC="transaction.completed";
    private static final String TRANSACTION_REFUNDED_TOPIC="transaction.refunded";
    private static final String TRANSACTION_FRAUD_DETECTED_TOPIC="fraud.detected";

    private final TransactionRepo transactionRepo;

    private final AccountServiceClient accountServiceClient;

    private final KafkaTemplate<String, Object > kafkaTemplate;

//    private final RedisTemplate<String,String> redisTemplate;

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Initiate a transaction
     *      * deducts via feign client account service
     *      * transaction as processing
     *      * send event to kafka
     * @param transactionRequest from accountService
     * @return the response
     */
    @Override
    public TransactionResponse transfer(TransactionRequest transactionRequest) {

//        Just make api call to account service to deduct the balance
//                and send the kafka template transaction initiated topics

        log.info("transfer request received {} to {} amount {}",
                transactionRequest.getSenderAccountNumber(),
                transactionRequest.getReceiverAccountNumber(),
                transactionRequest.getAmount());
        log.info("SAGA start ");

        //Saga step 1 deduct balance from sender

        String res = accountServiceClient.deductBalance(
                transactionRequest.getSenderAccountNumber(),
                transactionRequest.getAmount());

        Transaction transaction = TransactionMapper.mapToTransaction(transactionRequest);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setTransactionStatus(TransactionStatus.PROCESSING);
        transaction.setReferenceNumber(UUID.randomUUID().toString());

        Transaction savedTransaction = transactionRepo.save(transaction);

        log.info("Transaction saved as Processing");

        log.info("SAGA Step 2 Publish for Fraud Check");
        TransactionInitiatedEvent event = TransactionMapper.mapToTransactionInitiatedEvent(savedTransaction);
        log.info("TRANSACTION_INITIATED_TOPIC  send the event");

        //this event sent to fraud detection service consumes
        kafkaTemplate.send(TRANSACTION_INITIATED_TOPIC,savedTransaction.getId(), event);


        log.info("TRANSACTION_INITIATED_TOPIC sucessfully send the event");

        return TransactionMapper.mapToTransactionResponse(savedTransaction);

    }

    @Override
    public TransactionResponse getTransaction(String transactionId) {
        log.info("getTransaction request received {} ", transactionId);

       return TransactionMapper.mapToTransactionResponse(transactionRepo.findById(transactionId)
               .orElseThrow(()->new RuntimeException("No Transaction is Found")));
    }

    @Override
    public List<TransactionResponse> getTransactionsHistory(String accountNumber) {

        log.info("getTransactionsHistory request received {} ", accountNumber);
       return  transactionRepo.findBySenderAccountNumberOrderByCreatedAtDesc(accountNumber)
                .stream()
                .map(TransactionMapper::mapToTransactionResponse)
                .toList();
    }

    @Override
    public TransactionResponse verifyOTP(String transactionId, String otp) {
        log.info("OTP Verification for the transaction {} ", transactionId);

        Transaction transaction = transactionRepo.findById(transactionId).orElseThrow(
                ()->new RuntimeException("No Transaction is Found"));

        String otpKey = "verification:otp"+transactionId;

//        String storedOTP = redisTemplate.opsForValue().get(otpKey);

        String storedOTP = stringRedisTemplate.opsForValue().get(otpKey);
         if(storedOTP==null)
         {
             log.warn("OTP is expired for transaction {}",transactionId);
             compensateTransaction(transaction,"OTP is expired refund the money");

             return TransactionMapper.mapToTransactionResponse(transaction);

         }

         if(!storedOTP.equals(otp))
         {
             log.warn("Wrong OTP entered for transaction going to block the accunt {}",transactionId);
             blockAndCompensateTransaction(transaction,"Wrong OTP entered for transaction cancelled and amount refunded and block the sender account");
             return TransactionMapper.mapToTransactionResponse(transaction);
         }



         log.info("OTP verified successfully for transaction {}",transactionId);
        stringRedisTemplate.delete(otpKey);

         completeTransaction(transaction);

         return TransactionMapper.mapToTransactionResponse(transaction);
    }

    @Override
    public void performCleanTransaction(String transactionId) {


        //perform idempotency

        Transaction transaction = transactionRepo.findById(transactionId).orElseThrow(
                ()->new RuntimeException("No Transaction is Found"));

        log.info("Perform Clean Transaction No Fraud Check transaction {}",transactionId);

        //idempotency check
        if(transaction.getTransactionStatus()!= TransactionStatus.PROCESSING){
            log.warn("The transaction status is not processing  " + transaction.getTransactionStatus());
            return;
        }

        //Pending transaction

        completeTransaction(transaction);

        log.info("Perform Clean Transaction Successfully for transaction {}",transactionId);




    }

    private void blockAndCompensateTransaction(Transaction transaction,String reason) {
        //publish an event fraud-detected

        FraudDetectedEvent fraudDetectedEvent = new FraudDetectedEvent
                (transaction.getSenderAccountNumber());

        log.info("Block and Refunded Amount Event ");
        //consume by account Service to block the account
        kafkaTemplate.send(TRANSACTION_FRAUD_DETECTED_TOPIC,transaction.getId(),fraudDetectedEvent);


        log.info("Block and Refunded Amount successfully send the event");

        compensateTransaction(transaction,reason);




    }


    private void completeTransaction(Transaction transaction) {

        log.info("initiate transaction {}",transaction.getId());

        //send money to receiver bank because of clean transaction
        accountServiceClient.creditAmount(transaction.getReceiverAccountNumber(),transaction.getAmount());

        transaction.setTransactionStatus(TransactionStatus.COMPLETED);
        transaction.setFailureReason(null);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRepo.save(transaction);


        log.info("Transaction saved as Complete");

        TransactionCompletedEvent event = TransactionCompletedEvent
                .builder()
                .transactionId(transaction.getId())
                .senderAccountNUmber(transaction.getSenderAccountNumber())
                .receiverAccountNumber(transaction.getReceiverAccountNumber())
                .amount(transaction.getAmount())
                .reason("Completed Transaction")
                .build();
        // publish an event to users notification service

        kafkaTemplate.send(TRANSACTION_COMPLETED_TOPIC,transaction.getId(),event);

        log.info("Transaction Completed Event published to Notification Service");



    }

    private void compensateTransaction(Transaction transaction,String reason) {
        log.info("SAGA compensate refunding accountNumber {} " +
                "reason {}",transaction.getSenderAccountNumber(),reason);

//      Use feign client to creditBalance to sender

        //account refunded to sender account because of wrong OTP Entered
        accountServiceClient.creditAmount(transaction.getSenderAccountNumber(),transaction.getAmount());

        log.info("SAGA Refunded Amount successfully send the event");
        transaction.setTransactionStatus(TransactionStatus.FLAGGED);
        transaction.setFailureReason(reason);
        transactionRepo.save(transaction);

        //publish event so that user receive notification
        //create an event
        RefundEvent refundEvent = RefundEvent.builder()
                        .transactionId(transaction.getId())
                                .amount(transaction.getAmount())
                                        .senderAccountNumber(transaction.getSenderAccountNumber())
                                                .reason(transaction.getFailureReason())
                .build();

        log.info("Refund Event publish to Notification Service");

        kafkaTemplate.send(TRANSACTION_REFUNDED_TOPIC,transaction.getId(),refundEvent);

        log.info("SAGA Compensate Transaction Complete");













    }
}
