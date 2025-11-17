package com.realestate.applications.controller;

import com.realestate.applications.dto.*;
import com.realestate.applications.service.ApplicationService;
import com.realestate.common.dto.ApiResponse;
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
@Tag(name = "Applications", description = "Rental application management")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/listings/{listingId}/apply")
    @PreAuthorize("hasAnyRole('TENANT', 'ADMIN')")
    @Operation(summary = "Apply for rental", description = "Submit rental application")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyForRental(
            @PathVariable String listingId,
            @Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse response = applicationService.applyForRental(listingId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Application submitted successfully"));
    }

    @GetMapping("/listings/{listingId}/applications")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Get applications for listing")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> getApplicationsForListing(@PathVariable String listingId) {
        List<ApplicationResponse> responses = applicationService.getApplicationsForListing(listingId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @PutMapping("/applications/{id}/status")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Update application status")
    public ResponseEntity<ApiResponse<ApplicationResponse>> updateApplicationStatus(
            @PathVariable String id,
            @Valid @RequestBody ApplicationStatusRequest request) {
        ApplicationResponse response = applicationService.updateApplicationStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Application status updated"));
    }
}