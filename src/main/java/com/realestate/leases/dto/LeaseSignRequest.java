// LeaseSignRequest.java
package com.realestate.leases.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LeaseSignRequest {
    @NotBlank(message = "Signature data is required")
    private String signatureData;
}