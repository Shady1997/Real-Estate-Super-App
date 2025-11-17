// Payment DTOs
package com.realestate.payments.dto;

import com.realestate.payments.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CheckoutRequest {
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3)
    private String currency;

    @NotNull(message = "Payment method is required")
    private PaymentMethod method;

    private String description;
}


