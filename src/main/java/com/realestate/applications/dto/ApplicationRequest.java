// ApplicationRequest.java
package com.realestate.applications.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ApplicationRequest {
    @NotNull(message = "Move-in date is required")
    @Future(message = "Move-in date must be in the future")
    private LocalDate moveInDate;

    @NotNull(message = "Lease duration is required")
    @Min(value = 1, message = "Lease duration must be at least 1 month")
    private Integer leaseDurationMonths;

    @NotBlank(message = "Employment status is required")
    private String employmentStatus;

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Monthly income must be greater than 0")
    private BigDecimal monthlyIncome;

    private String employerName;
    private String message;
}