package com.banking.transactionservice.controller;

import com.banking.transactionservice.dto.request.TransactionRequest;
import com.banking.transactionservice.dto.response.TransactionResponse;
import com.banking.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transactions")
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;


    @PostMapping("/")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransactionRequest transactionRequest) {

        return  ResponseEntity.status(HttpStatus.CREATED).body(transactionService.transfer(transactionRequest));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable(name = "transactionId") String id ) {

        return ResponseEntity.status(HttpStatus.OK).body(transactionService.getTransaction(id));

    }

    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsHistory(@PathVariable String accountNumber)
    {
        return ResponseEntity.ok(transactionService.getTransactionsHistory(accountNumber));
    }



    @PostMapping("/verify/{transactionId}")
    public ResponseEntity<TransactionResponse> verifyOTP(
            @PathVariable String transactionId,
            @RequestParam String OTP
    )
    {
        log.info("verifyOTP transactionId:{}",transactionId);

        return ResponseEntity.ok(transactionService.verifyOTP(transactionId,OTP));
    }




}
