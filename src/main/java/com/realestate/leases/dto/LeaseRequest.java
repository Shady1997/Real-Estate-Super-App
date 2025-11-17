// LeaseRequest.java
package com.realestate.leases.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LeaseRequest {
    @NotBlank(message = "Listing ID is required")
    private String listingId;

    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Monthly rent is required")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal monthlyRent;

    @DecimalMin(value = "0.0")
    private BigDecimal securityDeposit;

    private String terms;
}