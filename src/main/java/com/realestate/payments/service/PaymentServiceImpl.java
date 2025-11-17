package com.realestate.payments.service;

import com.realestate.auth.entity.User;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.exception.ResourceNotFoundException;
import com.realestate.mock.MockPaymentGateway;
import com.realestate.payments.dto.*;
import com.realestate.payments.entity.Payment;
import com.realestate.payments.enums.PaymentStatus;
import com.realestate.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final MockPaymentGateway mockPaymentGateway;

    @Override
    @Transactional
    public PaymentResponse createCheckout(CheckoutRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Payment payment = Payment.builder()
                .user(user)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .method(request.getMethod())
                .description(request.getDescription())
                .build();

        payment = paymentRepository.save(payment);

        String transactionId = mockPaymentGateway.initiatePayment(
                payment.getId(),
                request.getAmount(),
                request.getCurrency()
        );

        payment.setTransactionId(transactionId);
        payment.setStatus(PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);

        return mapToResponse(payment);
    }

    @Override
    @Transactional
    public void handleWebhook(WebhookRequest request) {
        Payment payment = paymentRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setStatus(request.getStatus());
        if (request.getStatus() == PaymentStatus.COMPLETED) {
            payment.setCompletedAt(LocalDateTime.now());
        }

        paymentRepository.save(payment);
    }

    @Override
    public PaymentResponse getPaymentById(String id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .userId(payment.getUser().getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus().name())
                .method(payment.getMethod() != null ? payment.getMethod().name() : null)
                .transactionId(payment.getTransactionId())
                .description(payment.getDescription())
                .createdAt(payment.getCreatedAt())
                .completedAt(payment.getCompletedAt())
                .build();
    }
}