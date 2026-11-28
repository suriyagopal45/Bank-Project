package com.banking.account_service.exceptions;

public class AccountExistException extends RuntimeException {
    public AccountExistException(String message)
    {
        super(message);
    }

}
