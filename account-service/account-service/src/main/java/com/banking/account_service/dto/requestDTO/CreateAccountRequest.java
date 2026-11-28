package com.banking.account_service.dto.requestDTO;

import com.banking.account_service.enums.AccountType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @NotBlank(message = "Name is Required for creating an Account")
    private String accountHolderName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid Email Format")
    private String email;

    @NotBlank(message = "Phone Number is required")
    private String phone;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @NotNull(message = "Initial Deposit is Required")
    @Positive(message = "Initial Deposit is Positive")
    @Min(value = 1000,message = "Initial Deposit Amount will be greater than 1000")
    private BigDecimal initialDeposit;



}
