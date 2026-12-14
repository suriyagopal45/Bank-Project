package com.banking.transactionservice.mapper;

import com.banking.transactionservice.dto.request.TransactionRequest;
import com.banking.transactionservice.dto.response.TransactionResponse;
import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.messaging.events.TransactionInitiatedEvent;
import com.banking.transactionservice.service.TransactionService;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public static Transaction mapToTransaction(TransactionRequest request)
    {
       return Transaction.builder()
                .senderAccountNumber(request.getSenderAccountNumber())
                .receiverAccountNumber(request.getReceiverAccountNumber())
                .amount(request.getAmount())
                .description(request.getDescription())
                .build();

    }

    public static TransactionInitiatedEvent mapToTransactionInitiatedEvent(Transaction savedTransaction) {
        return TransactionInitiatedEvent.builder()
                .senderAccountNumber(savedTransaction.getSenderAccountNumber())
                .receiverAccountNumber(savedTransaction.getReceiverAccountNumber())
                .amount(savedTransaction.getAmount())
                .description(savedTransaction.getDescription())
                .build();
    }

    public static TransactionResponse mapToTransactionResponse(Transaction savedTransaction) {

        return TransactionResponse.builder()
                .id(savedTransaction.getId())
                .senderAccountNumber(savedTransaction.getSenderAccountNumber())
                .receiverAccountNumber(savedTransaction.getReceiverAccountNumber())
                .amount(savedTransaction.getAmount())
                .transactionType(savedTransaction.getTransactionType())
                .transactionStatus(savedTransaction.getTransactionStatus())
                .description(savedTransaction.getDescription())
                .failureReason(savedTransaction.getFailureReason())
                .referenceNumber(savedTransaction.getReferenceNumber())
                .createdAt(savedTransaction.getCreatedAt())
                .completedAt(savedTransaction.getCompletedAt())
                .build();
    }
}
