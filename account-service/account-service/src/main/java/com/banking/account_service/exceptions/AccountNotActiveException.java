package com.banking.account_service.exceptions;

public class AccountNotActiveException extends RuntimeException{
    public AccountNotActiveException(String message)
    {
        super(message);
    }
}
