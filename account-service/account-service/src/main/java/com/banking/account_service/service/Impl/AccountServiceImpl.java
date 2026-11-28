package com.banking.account_service.service.Impl;

import com.banking.account_service.dto.requestDTO.CreateAccountRequest;
import com.banking.account_service.dto.responseDTO.AccountResponse;
import com.banking.account_service.entity.Account;
import com.banking.account_service.enums.AccountStatus;
import com.banking.account_service.enums.AccountType;
import com.banking.account_service.exceptions.AccountExistException;
import com.banking.account_service.exceptions.AccountNotFoundException;
import com.banking.account_service.mapper.AccountMapper;
import com.banking.account_service.repository.AccountRepository;
import com.banking.account_service.service.AccountService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    private static final SecureRandom random = new SecureRandom();

    @Override
    public BigDecimal getBalance(String accountNumber) {
        log.info("AccountService getBalance");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        return account.getBalance();
    }

    @Override
    public AccountResponse getAccountByAccountNumber(String accountNumber) {

        log.info("AccountService getAccountByAccountNumber");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        return AccountMapper.mapToAccountResponse(account);

    }

    @Override
    public AccountResponse createAccount(CreateAccountRequest request) {

        log.info("Creating Account for "+request.getAccountHolderName());

        if(accountRepository.existsByEmail(request.getEmail()))
        {
            log.info("Account already exists for "+request.getAccountHolderName());
            throw new AccountExistException("Account already exists" + request.getEmail());
        }

        //if not exist create an account using builder

        //generate an account Number
        Account account = AccountMapper.mapToAccount(request);
        account.setAccountNumber(generateAccountNumber());
        account.setDailyTransactionLimit(generateDailyTransactionLimit(request.getAccountType()));

        Account savedAccount = accountRepository.save(account);
        log.info("Account is created successfully for "+request.getAccountHolderName());

        return AccountMapper.mapToAccountResponse(savedAccount);





    }

    //based on account type it assigns the limit
    private BigDecimal generateDailyTransactionLimit(AccountType accountType) {
        if(accountType==AccountType.SAVINGS)
        {
            return new BigDecimal("100000");
        }
        return new BigDecimal("500000");
    }



    //Generate unique 12-digit account Number
    private String generateAccountNumber() {

        String accountNumber ;
        do {
            long number  = random.nextLong(1_000_000_000_000L);
            //create a random number from to 0 to this long
            /*
            String format if generate 123
            this thing format to 0000000000123
            until it generate the unique one
             */
            accountNumber = String.format("%012d", number);
        }while (accountRepository.existsByAccountNumber(accountNumber));

      return accountNumber;
    }

    @Override
    public void blockAccount(String accountNumber) {
        return ;
    }

    @Override
    public void deductBalance(String accountNumber, BigDecimal amount) {

    }

    @Override
    public void creditBalance(String accountNumber, BigDecimal amount) {

    }
}
