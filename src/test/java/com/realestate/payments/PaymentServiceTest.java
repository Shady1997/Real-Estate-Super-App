package com.realestate.payments;

import com.realestate.auth.entity.User;
import com.realestate.auth.enums.UserRole;
import com.realestate.auth.repository.UserRepository;
import com.realestate.payments.dto.CheckoutRequest;
import com.realestate.payments.dto.PaymentResponse;
import com.realestate.payments.enums.PaymentMethod;
import com.realestate.payments.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PaymentServiceTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        user = User.builder()
                .fullName("Test User")
                .email("user@example.com")
                .password("password")
                .role(UserRole.TENANT)
                .city("Riyadh")
                .country("Saudi Arabia")
                .build();
        user = userRepository.save(user);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities())
        );
    }

    @Test
    void testCreateCheckout() {
        CheckoutRequest request = new CheckoutRequest();
        request.setAmount(BigDecimal.valueOf(5000));
        request.setCurrency("SAR");
        request.setMethod(PaymentMethod.CREDIT_CARD);
        request.setDescription("Rent payment");

        PaymentResponse response = paymentService.createCheckout(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertNotNull(response.getTransactionId());
        assertEquals("PROCESSING", response.getStatus());
        assertEquals(user.getId(), response.getUserId());
    }
}