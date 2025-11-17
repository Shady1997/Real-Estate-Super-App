package com.realestate.leases.controller;

import com.realestate.common.dto.ApiResponse;
import com.realestate.leases.dto.*;
import com.realestate.leases.service.LeaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/leases")
@RequiredArgsConstructor
@Tag(name = "Leases", description = "Lease management with e-signature")
public class LeaseController {

    private final LeaseService leaseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Create lease", description = "Create new lease agreement")
    public ResponseEntity<ApiResponse<LeaseResponse>> createLease(@Valid @RequestBody LeaseRequest request) {
        LeaseResponse response = leaseService.createLease(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Lease created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get lease by ID")
    public ResponseEntity<ApiResponse<LeaseResponse>> getLeaseById(@PathVariable String id) {
        LeaseResponse response = leaseService.getLeaseById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/sign")
    @Operation(summary = "Sign lease", description = "Sign lease with mock e-signature")
    public ResponseEntity<ApiResponse<LeaseResponse>> signLease(
            @PathVariable String id,
            @Valid @RequestBody LeaseSignRequest request) {
        LeaseResponse response = leaseService.signLease(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Lease signed successfully"));
    }
}