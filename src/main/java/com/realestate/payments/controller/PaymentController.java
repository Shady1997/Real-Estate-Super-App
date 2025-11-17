// PaymentController.java
package com.realestate.payments.controller;

import com.realestate.common.dto.ApiResponse;
import com.realestate.payments.dto.*;
import com.realestate.payments.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment processing (mocked)")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/checkout")
    @Operation(summary = "Create payment checkout", description = "Initiate payment with mock gateway")
    public ResponseEntity<ApiResponse<PaymentResponse>> createCheckout(@Valid @RequestBody CheckoutRequest request) {
        PaymentResponse response = paymentService.createCheckout(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment initiated"));
    }

    @PostMapping("/webhook")
    @Operation(summary = "Payment webhook", description = "Mock webhook for payment updates")
    public ResponseEntity<ApiResponse<Void>> handleWebhook(@RequestBody WebhookRequest request) {
        paymentService.handleWebhook(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Webhook processed"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable String id) {
        PaymentResponse response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
