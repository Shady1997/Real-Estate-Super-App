package com.realestate.payments.dto;

import com.realestate.payments.enums.PaymentStatus;
import lombok.Data;

@Data
public class WebhookRequest {
    private String transactionId;
    private PaymentStatus status;
}