package com.banking.transactionservice.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    @NotBlank(message = "Sender Account Number is Empty")
    private String senderAccountNumber;


    @NotBlank(message = "Receiver Account Number is Empty")
    private String receiverAccountNumber;

    @NotNull(message = "Amount is Required")
    @Positive(message = "Amount is Positive")
    private BigDecimal amount;

    private String description;





}
