package com.banking.account_service.service;


import com.banking.account_service.dto.requestDTO.CreateAccountRequest;
import com.banking.account_service.dto.responseDTO.AccountResponse;
import jakarta.validation.Valid;

import java.math.BigDecimal;

public interface AccountService {


    BigDecimal getBalance(String accountNumber);

    AccountResponse getAccountByAccountNumber(String accountNumber);

    AccountResponse createAccount(@Valid CreateAccountRequest request);

    void blockAccount(String accountNumber);

    void deductBalance(String accountNumber, BigDecimal amount);

    void creditBalance(String accountNumber, BigDecimal amount);
}
