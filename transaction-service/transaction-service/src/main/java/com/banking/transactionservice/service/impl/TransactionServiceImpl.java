package com.banking.transactionservice.service.impl;

import com.banking.transactionservice.clients.AccountServiceClient;
import com.banking.transactionservice.dto.request.TransactionRequest;
import com.banking.transactionservice.dto.response.TransactionResponse;
import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.enums.TransactionStatus;
import com.banking.transactionservice.enums.TransactionType;
import com.banking.transactionservice.mapper.TransactionMapper;
import com.banking.transactionservice.messaging.events.TransactionInitiatedEvent;
import com.banking.transactionservice.repository.TransactionRepo;
import com.banking.transactionservice.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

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

    private final TransactionRepo transactionRepo;

    private final AccountServiceClient accountServiceClient;

    private final KafkaTemplate<String, Object > kafkaTemplate;


    /**
     * Initiate a transaction
     *      * deducts via feign client account service
     *      * transaction as processing
     *      * send event to kafka
     * @param transactionRequest
     * @return the response
     */
    @Override
    public TransactionResponse transfer(TransactionRequest transactionRequest) {

        /**
         * Just make api call to acount service to deduct the balance
         * and send the kafka template transaction initiated topics
         */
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
        return null;
    }
}
