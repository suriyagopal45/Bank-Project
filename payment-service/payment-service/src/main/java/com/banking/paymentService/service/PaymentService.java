package com.banking.paymentService.service;
import com.banking.paymentService.dto.request.CreatePaymentRequest;
import com.banking.paymentService.dto.request.WebHookHandlingRequest;
import com.banking.paymentService.dto.response.PaymentOrderResponse;
import com.banking.paymentService.entity.Payment;
import com.banking.paymentService.enums.PaymentStatus;
import com.banking.paymentService.mapper.PaymentMapper;
import com.banking.paymentService.messaging.events.PaymentFailureEvent;
import com.banking.paymentService.messaging.events.PaymentSuccessEvent;
import com.banking.paymentService.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {


    private final PaymentRepository paymentRepository;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String PAYMENT_COMPLETED_TOPIC = "payment-completed";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed";



    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret-id}")
    private  String keySecret;

    /**
     * Create razorpay payment request
     * FLOW:
     * 1) Create Order in Razorpay
     * 2) Save the details in DB
     * 3) Return the response to front end
     * 4) Front end shows razorpay checkout
     * 5) User pays
     * 6) Razorpay calls webhook and catch the event based on user actions
     *
     * @param request From Request Body
     * @return PaymentOrderResponse to User
     */
    public PaymentOrderResponse createOrder(CreatePaymentRequest request) throws RazorpayException {

        log.info("Received request createOrder for {} amount {} ", request.getAccountNumber(),
                request.getAmount());

        log.info("Creating Order in Razorpay for accountNumber {}", request.getAccountNumber());

        RazorpayClient razorpayClient = new RazorpayClient(keyId,keySecret);

        //Converted Amount

        int convertedAmount = request.getAmount()
                .movePointRight(2)
                .intValueExact();

        if (convertedAmount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        //create a JSONObject

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("amount",convertedAmount);
        jsonObject.put("currency","USD/INR");
        jsonObject.put("receipt","rcpt_"+System.currentTimeMillis()+UUID.randomUUID().toString()
                .replace("-","").substring(0,10));

        //create an order to razorPay

        Order razorpayOrder = razorpayClient.Orders.create(jsonObject);

        //created

        String id= razorpayOrder.get("id").toString();

        log.info("Razorpay order created for account number {} AND ID {}",request.getAccountNumber()
        ,id);

        //First Job is DONE Create Order in Razorpay
        //Second  Save Payment to Database



        Payment payment = PaymentMapper.mapToPaymentFromOrder(id,request);

        Payment savedPayment = paymentRepository.save(payment);

        PaymentOrderResponse paymentOrderResponse = PaymentMapper.mapToPaymentOrderResponse(savedPayment);
        paymentOrderResponse.setRazorpayKeyId(keyId);

        return paymentOrderResponse;

        //save to DB

    }



    //capture events by payment gateway

    public void handleWebHook(WebHookHandlingRequest webHookHandlingRequest) {
        log.info("Received Razorpay Webhook {}",webHookHandlingRequest.event());

//        {
//            "event": "payment.captured",
//                "payload": {
//            "payment": {
//                "entity": {
//                    "id": "pay_123",
//                            "order_id": "order_123",
//                            "amount": 15000,
//                            "status": "captured"
//                }
//            }
//        }
//        } RazorPay returns in this format    instead of creating multiple records use JsonNode

//        So My record is
//        public record WebHookHandlingRequest(
//                String entity,
//                String account_id,
//                String event,
//                List<String> contains,
//                JsonNode payload,
//                Long created_at
//        ) {}

        JsonNode entity = webHookHandlingRequest.payload()
                .path("payment")
                .path("entity");



        String orderId = entity.path("order_id").asString();
        String paymentId = entity.path("id").asString();


        if("payment.captured".equals(webHookHandlingRequest.event())){
            log.info("Payment success for orderId {}, paymentId {}", orderId, paymentId);
            handlePaymentSuccess(orderId,paymentId);

        }
        else if("payment.failed".equals(webHookHandlingRequest.event()))
        {
            log.warn("Payment failed for orderId {}, paymentId {}", orderId, paymentId);
            handlePaymentFailure(orderId,paymentId);
        }



    }

    private void handlePaymentFailure(String orderId,String paymentId) {

        try {
            Payment payment  = paymentRepository.findByRazorpayOrderId(orderId)
                    .orElseThrow(()-> new RuntimeException("Payment not found for orderId " + orderId));

            payment.setRazorpayPaymentId(paymentId);
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Payment failed via Razorpay");

            paymentRepository.save(payment);

            //publish an event

            PaymentFailureEvent event = PaymentFailureEvent
                    .builder()
                    .paymentId(payment.getId())
                    .accountNumber(payment.getAccountNumber())
                    .amount(payment.getAmount())
                    .reason(payment.getFailureReason()).build();



            log.info("Publish an event for failed payment {}", event);

            kafkaTemplate.send(PAYMENT_FAILED_TOPIC,event.paymentId(),event);

        }
        catch (Exception e) {
            log.info("Error handling payment failure {}",e.getMessage());
        }

    }


    private void handlePaymentSuccess(String orderId,String paymentId) {

        //        Fetch Payment from Payment Repo
//update to complete
        //publish an  event payment success

        try {
            Payment payment  = paymentRepository.findByRazorpayOrderId(orderId)
                    .orElseThrow(()-> new RuntimeException("Payment not found for orderId " + orderId));

            payment.setRazorpayPaymentId(paymentId);
            payment.setPaymentStatus(PaymentStatus.COMPLETED);

            paymentRepository.save(payment);

            //create an event to publish

            PaymentSuccessEvent event = PaymentSuccessEvent
                    .builder()
                            .paymentId(payment.getId())
                                    .accountNumber(payment.getAccountNumber())
                    .amount(payment.getAmount())
                    .razorpayPaymentId(paymentId).build();

            log.info("Publish Payment successful event {}" , payment.getId());

            kafkaTemplate.send(PAYMENT_COMPLETED_TOPIC,payment.getId(),event);

            log.info("Payment Completed for {}", payment.getId());



        }
        catch (Exception e){
            log.error("Error handling payment success {}",e.getMessage());
        }
    }


}


