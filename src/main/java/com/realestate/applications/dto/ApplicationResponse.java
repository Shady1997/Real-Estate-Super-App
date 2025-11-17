// ApplicationResponse.java
package com.realestate.applications.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ApplicationResponse {
    private String id;
    private String listingId;
    private String listingTitle;
    private String applicantId;
    private String applicantName;
    private String applicantEmail;
    private String status;
    private LocalDate moveInDate;
    private Integer leaseDurationMonths;
    private String employmentStatus;
    private BigDecimal monthlyIncome;
    private String employerName;
    private String message;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}