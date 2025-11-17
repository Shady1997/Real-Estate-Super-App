package com.realestate.maintenance.dto;

import com.realestate.maintenance.enums.MaintenanceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MaintenanceResponse {
    private String id;
    private String listingId;
    private String reportedById;
    private String reportedByName;
    private String assignedToId;
    private String assignedToName;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}

