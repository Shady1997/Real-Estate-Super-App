// PaymentService & Impl
package com.realestate.payments.service;

import com.realestate.payments.dto.*;

public interface PaymentService {
    PaymentResponse createCheckout(CheckoutRequest request);
    void handleWebhook(WebhookRequest request);
    PaymentResponse getPaymentById(String id);
}