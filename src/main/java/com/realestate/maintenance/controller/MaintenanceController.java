package com.realestate.maintenance.controller;

import com.realestate.common.dto.ApiResponse;
import com.realestate.maintenance.dto.*;
import com.realestate.maintenance.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Maintenance", description = "Maintenance request management")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @PostMapping("/listings/{listingId}/maintenance")
    @PreAuthorize("hasAnyRole('TENANT', 'LANDLORD', 'ADMIN')")
    @Operation(summary = "Create maintenance request")
    public ResponseEntity<ApiResponse<MaintenanceResponse>> createMaintenanceRequest(
            @PathVariable String listingId,
            @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceResponse response = maintenanceService.createMaintenanceRequest(listingId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Maintenance request created"));
    }

    @GetMapping("/maintenance/{id}")
    @Operation(summary = "Get maintenance request by ID")
    public ResponseEntity<ApiResponse<MaintenanceResponse>> getMaintenanceById(@PathVariable String id) {
        MaintenanceResponse response = maintenanceService.getMaintenanceById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/maintenance/{id}/assign")
    @PreAuthorize("hasAnyRole('LANDLORD', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Assign maintenance request")
    public ResponseEntity<ApiResponse<MaintenanceResponse>> assignMaintenance(
            @PathVariable String id,
            @Valid @RequestBody MaintenanceAssignRequest request) {
        MaintenanceResponse response = maintenanceService.assignMaintenance(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Maintenance request assigned"));
    }

    @PostMapping("/maintenance/{id}/status")
    @PreAuthorize("hasAnyRole('LANDLORD', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Update maintenance status")
    public ResponseEntity<ApiResponse<MaintenanceResponse>> updateMaintenanceStatus(
            @PathVariable String id,
            @Valid @RequestBody MaintenanceStatusRequest request) {
        MaintenanceResponse response = maintenanceService.updateMaintenanceStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Maintenance status updated"));
    }
    @GetMapping("/maintenance/my-tickets")
    @PreAuthorize("hasAnyRole('TENANT', 'LANDLORD', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get current user's maintenance tickets")
    public ResponseEntity<ApiResponse<List<MaintenanceResponse>>> getMyTickets() {
        List<MaintenanceResponse> response = maintenanceService.getMyTickets();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}