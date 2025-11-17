package com.realestate.payments.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private String id;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String method;
    private String transactionId;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
