package com.banking.paymentService.mapper;

import com.banking.paymentService.dto.request.CreatePaymentRequest;
import com.banking.paymentService.dto.response.PaymentOrderResponse;
import com.banking.paymentService.entity.Payment;
import com.banking.paymentService.enums.PaymentStatus;
import com.razorpay.Order;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public static Payment mapToPaymentFromOrder(String id, CreatePaymentRequest request)
    {
        return Payment.builder()
                .id(id)
                .accountNumber(request.getAccountNumber())
                .amount(request.getAmount())
                .currency("USD/INR")
                .paymentStatus(PaymentStatus.CREATED)
                .description(request.getDescription())
                .build();
    }


    public static PaymentOrderResponse mapToPaymentOrderResponse(Payment payment)
    {
        return PaymentOrderResponse.builder()
                .paymentId(payment.getId())
                .razorpayOrderId(payment.getRazorpayOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentStatus("CREATED")
                .build();
    }


}
