package com.realestate.maintenance.dto;

import com.realestate.maintenance.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
public class MaintenanceRequest {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Priority is required")
    private MaintenancePriority priority;

    private String category;
}