package com.realestate.maintenance.dto;

import com.realestate.maintenance.enums.MaintenanceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
public class MaintenanceStatusRequest {
    @NotNull(message = "Status is required")
    private MaintenanceStatus status;
}
