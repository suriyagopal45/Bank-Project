package com.banking.notificationService.messaging.consumer;

import com.banking.notificationService.messaging.events.TransactionOTPEvent;
import com.banking.notificationService.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class OTPEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "transaction.otp.generated",groupId = "notification-service")
    public void consumeTransactionOTPEvent(
            @Header String key,@Payload TransactionOTPEvent transactionOTPEvent) {

        try {
            String accountNumber = transactionOTPEvent.accountNumber();
            String reason = transactionOTPEvent.reason();
            String otp = transactionOTPEvent.OTP();
            BigDecimal amount = transactionOTPEvent.amount();
            String transactionId = transactionOTPEvent.transactionId();


            log.info("Received transaction OTP event in Notification Service for transaction id {} amount" +
                    "{} accountNumber {}",transactionId,amount,accountNumber);

            // to send the alert to the user notification regarding otp
            notificationService.sendAlert(accountNumber,
                    "TRANSACTION VERIFICATION REQUIRED",
                    String.format(
                            "Suspicious Activity Detected on your account %n"+
                             "Reason %s%n"+
                            "Enter OTP to initiate a transaction %n"+
                            "Your OTP is %s %n "+
                            "If this wasn't you Ignore this message  %n",reason,otp
                    )
            );

        }
        catch (Exception e) {
            log.error("Error Sending OTP Notification consuming OTP Event Consumer {}",e.getMessage());

        }


    }



}
