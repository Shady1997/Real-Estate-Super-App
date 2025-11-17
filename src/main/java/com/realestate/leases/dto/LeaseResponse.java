// LeaseResponse.java
package com.realestate.leases.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class LeaseResponse {
    private String id;
    private String listingId;
    private String tenantId;
    private String tenantName;
    private String landlordId;
    private String landlordName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal monthlyRent;
    private BigDecimal securityDeposit;
    private String status;
    private String terms;
    private Boolean landlordSigned;
    private Boolean tenantSigned;
    private LocalDateTime landlordSignedAt;
    private LocalDateTime tenantSignedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}