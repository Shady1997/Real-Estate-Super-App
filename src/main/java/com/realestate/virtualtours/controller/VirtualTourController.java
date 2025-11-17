package com.realestate.virtualtours.controller;

import com.realestate.common.dto.ApiResponse;
import com.realestate.virtualtours.dto.*;
import com.realestate.virtualtours.service.VirtualTourService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Virtual Tours", description = "Virtual tour management")
public class VirtualTourController {

    private final VirtualTourService virtualTourService;

    @PostMapping("/listings/{listingId}/virtual-tours")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Create virtual tour", description = "Generate mock virtual tour for listing")
    public ResponseEntity<ApiResponse<VirtualTourResponse>> createVirtualTour(
            @PathVariable String listingId,
            @Valid @RequestBody VirtualTourRequest request) {
        VirtualTourResponse response = virtualTourService.createVirtualTour(listingId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Virtual tour created successfully"));
    }

    @GetMapping("/virtual-tours/{id}")
    @Operation(summary = "Get virtual tour by ID")
    public ResponseEntity<ApiResponse<VirtualTourResponse>> getVirtualTourById(@PathVariable String id) {
        VirtualTourResponse response = virtualTourService.getVirtualTourById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}