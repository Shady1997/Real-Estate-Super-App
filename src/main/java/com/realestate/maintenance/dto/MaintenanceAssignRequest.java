package com.realestate.maintenance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MaintenanceAssignRequest {
    @NotBlank(message = "Assigned to ID is required")
    private String assignedToId;
}