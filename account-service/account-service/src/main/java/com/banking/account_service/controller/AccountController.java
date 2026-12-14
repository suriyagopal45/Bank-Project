package com.banking.account_service.controller;

import com.banking.account_service.dto.requestDTO.CreateAccountRequest;
import com.banking.account_service.dto.responseDTO.AccountResponse;
import com.banking.account_service.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
@RestControllerAdvice
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    @PostMapping
    public ResponseEntity<AccountResponse>  createAccount
            (@Valid @RequestBody CreateAccountRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));

    }


    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountByAccountNumber
            (@PathVariable(name = "accountNumber") String accountNumber) {

        return ResponseEntity.status(HttpStatus.OK).body(accountService.getAccountByAccountNumber(accountNumber));
    }

    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<BigDecimal> getBalance
            (@PathVariable(name = "accountNumber") String accountNumber) {

        return ResponseEntity.status(HttpStatus.OK).body(accountService.getBalance(accountNumber));
    }


/*
PatchMapping For a Block Account operation,
I recommend using PATCH because you are changing only one property of an existing account.
 */
    @PatchMapping("/block/{accountNumber}")
    public ResponseEntity<String> blockAccount
            (@PathVariable(name = "accountNumber") String accountNumber) {

        accountService.blockAccount(accountNumber);
        return ResponseEntity.ok("Account is Blocked");
    }


    /*
    SAGA Operations

    1) Deduct Balance called by transaction service when transfer is initiated
     */

    @PutMapping("/deduct/{accountNumber}")
    public ResponseEntity<String> deductBalance
            (@PathVariable String accountNumber,
             @RequestParam BigDecimal amount)
    {
        accountService.deductBalance(accountNumber,amount);
        return new ResponseEntity<>("Amount deducted Successfully", HttpStatus.OK);

    }


    /*
    Saga
    Compensating Operations
    called by transaction service in two scenarios
    1) FRAUD DETECTED  --> REFUND THE MONEY TO SENDER
    2) TRANSACTION COMPLETED --> CREDIT THE AMOUNT TO RECEIVER
     */


    @PutMapping("/credit/{accountNumber}")
    public ResponseEntity<String> creditAmount(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount
    )
    {
        accountService.creditBalance(accountNumber,amount);

        return ResponseEntity.ok("Amount credited Successfully");
    }






}
