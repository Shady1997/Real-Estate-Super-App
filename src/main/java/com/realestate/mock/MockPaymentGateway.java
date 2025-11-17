// MockPaymentGateway.java
package com.realestate.mock;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class MockPaymentGateway {

    public String initiatePayment(String paymentId, BigDecimal amount, String currency) {
        // Generate mock transaction ID
        return "MOCK_TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public boolean verifyPayment(String transactionId) {
        // Mock verification - always returns true
        return true;
    }

    public String refundPayment(String transactionId, BigDecimal amount) {
        return "MOCK_REFUND_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}