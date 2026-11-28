package com.banking.account_service.service.Impl;

import com.banking.account_service.dto.requestDTO.CreateAccountRequest;
import com.banking.account_service.dto.responseDTO.AccountResponse;
import com.banking.account_service.entity.Account;
import com.banking.account_service.enums.AccountStatus;
import com.banking.account_service.enums.AccountType;
import com.banking.account_service.exceptions.AccountExistException;
import com.banking.account_service.exceptions.AccountNotActiveException;
import com.banking.account_service.exceptions.AccountNotFoundException;
import com.banking.account_service.mapper.AccountMapper;
import com.banking.account_service.repository.AccountRepository;
import com.banking.account_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    private static final SecureRandom random = new SecureRandom();

    /**
     * Get Balance by Account Number
     * @param accountNumber
     * @return
     */
    @Override
    public BigDecimal getBalance(String accountNumber) {
        log.info("AccountService getBalance");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        return account.getBalance();
    }

    /**
     * Get Account by account Number
     * @param accountNumber
     * @return
     */
    @Override
    public AccountResponse getAccountByAccountNumber(String accountNumber) {

        log.info("AccountService getAccountByAccountNumber");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        return AccountMapper.mapToAccountResponse(account);

    }

    /**
     * Create Account
     * @param request
     * @return
     */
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
    /**
     *
     * Block Account called by Block detection Service via kafka
     * @param accountNumber
     */
    @Override
    public void blockAccount(String accountNumber) {

        log.info("Blocking Account Because of  Fraud Detection {} ",accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        account.setAccountStatus(AccountStatus.BLOCKED);
        accountRepository.save(account);

        log.info("Account is blocked successfully for "+accountNumber);

        return ;
    }

    /**
     * Deduct balance from sender account
     * this method called by transaction service
     * @param accountNumber
     * @param amount
     */
    @Override
    public void deductBalance(String accountNumber, BigDecimal amount) {
        log.info("Deducting balance for Account {} amount of {}",accountNumber,amount);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        if(account.getAccountStatus()!=AccountStatus.ACTIVE)
        {
            throw new AccountNotActiveException("Account is not active "+accountNumber);

        }

        if(account.getBalance().compareTo(amount)<0)
        {
            throw new RuntimeException("Insufficient funds");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        log.info("Money  is deducted successfully for "+accountNumber);
        log.info("Cuurent balance is {}",account.getBalance());
        return ;

    }

    /**
     * Credit Balance
     * Called By kafka add amount
     * @param accountNumber
     * @param amount
     */

    @Override
    public void creditBalance(String accountNumber, BigDecimal amount) {

        log.info("Crediting  balance for Account {} amount of {}",accountNumber,amount);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));

        if(account.getAccountStatus()!=AccountStatus.ACTIVE)
        {
            throw new AccountNotActiveException("Account is not active "+accountNumber);

        }
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        log.info("Money  is credited successfully for "+accountNumber);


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
}
