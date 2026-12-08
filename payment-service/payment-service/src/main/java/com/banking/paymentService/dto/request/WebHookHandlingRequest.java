package com.banking.paymentService.dto.request;

import tools.jackson.databind.JsonNode;

import java.util.List;
//razorPay returns in this format


public record WebHookHandlingRequest(
        String entity,
        String account_id,
        String event,
        List<String> contains,
        JsonNode payload,
        Long created_at
) {}