package com.banking.notificationService.messaging.consumer;

import com.banking.notificationService.messaging.events.TransactionOTPEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class OTPEventConsumer {

    @KafkaListener(topics = "transaction.otp.generated",groupId = "notification-service")
    public void consumeTransactionOTPEvent(TransactionOTPEvent transactionOTPEvent) {

        try {
            String accountNumber = transactionOTPEvent.accountNumber();
            String reason = transactionOTPEvent.reason();
            String otp = transactionOTPEvent.OTP();
            BigDecimal amount = transactionOTPEvent.amount();
            String transactionId = transactionOTPEvent.transactionId();


            log.info("Received transaction OTP event in Notification Service for transaction id {} amount" +
                    "{} accountNumber {}",transactionId,amount,accountNumber);

            // to send the alert to the user notification regarding otp
            sendAlert(accountNumber,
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
            log.error("Error Sending OTP Notification {}",e.getMessage());

        }


    }

    private void sendAlert(String accountNumber,String subject, String message) {

        //send alerts to user to receive the notification


    }

}
