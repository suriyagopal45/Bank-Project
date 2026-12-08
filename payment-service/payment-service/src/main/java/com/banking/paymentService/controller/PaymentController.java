package com.banking.paymentService.controller;

import com.banking.paymentService.dto.request.CreatePaymentRequest;
import com.banking.paymentService.dto.request.WebHookHandlingRequest;
import com.banking.paymentService.dto.response.PaymentOrderResponse;
import com.banking.paymentService.service.PaymentService;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;



    @PostMapping("/create-order")
    public ResponseEntity<PaymentOrderResponse> createOrder(
            @Valid @RequestBody CreatePaymentRequest request) throws RazorpayException {

        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createOrder(request));
    }


//    Razorpay WebHook Endpoint
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebHook(
            @RequestBody WebHookHandlingRequest webHookHandlingRequest
            )
    {
        paymentService.handleWebHook(webHookHandlingRequest);
        return  ResponseEntity.status(HttpStatus.OK).body("WebHook handled successfully");
    }


}
