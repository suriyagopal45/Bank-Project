package com.banking.notificationService.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class NotificationService {

    public void sendAlert(String accountNumber, String subject,String message) {

//Now we send Alert in Logs
        //Later Use other api Twilio APi  send sms to whatsapp

        //Java mails to send emails


        log.info("----------------------------------------------------------");
        log.info("Account Number :{}", accountNumber);
        log.info("Subject :{}", subject);
        log.info("Message :{}", message);
        log.info("----------------------------------------------------");

    }
}
