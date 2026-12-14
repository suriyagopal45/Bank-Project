package com.banking.account_service.mapper;

import com.banking.account_service.dto.requestDTO.CreateAccountRequest;
import com.banking.account_service.dto.responseDTO.AccountResponse;
import com.banking.account_service.entity.Account;
import com.banking.account_service.enums.AccountStatus;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {


    public static AccountResponse mapToAccountResponse(Account savedAccount) {

        return AccountResponse.builder()
                .id(savedAccount.getId())
                .accountNumber(savedAccount.getAccountNumber())
                .accountHolderName(savedAccount.getAccountHolderName())
                .email(savedAccount.getEmail())
                .phone(savedAccount.getPhone())
                .accountType(savedAccount.getAccountType())
                .status(savedAccount.getAccountStatus())
                .balance(savedAccount.getBalance())
                .dailyTransactionLimit(savedAccount.getDailyTransactionLimit())
                .createAt(savedAccount.getCreatedAt())
                .build();
    }


    public static Account mapToAccount(CreateAccountRequest request) {

        return Account.builder()
                .accountHolderName(request.getAccountHolderName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .accountType(request.getAccountType())
                .balance(request.getInitialDeposit())
                .accountStatus(AccountStatus.ACTIVE)
                .build();

    }
}


