package com.banking.transactionservice.service;

import com.banking.transactionservice.dto.request.TransactionRequest;
import com.banking.transactionservice.dto.response.TransactionResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.List;


public interface TransactionService {
    TransactionResponse transfer(@Valid TransactionRequest transactionRequest);

    TransactionResponse getTransaction(String transactionId);

    List<TransactionResponse> getTransactionsHistory(String id);

    TransactionResponse verifyOTP(String transactionId, String otp);


}
