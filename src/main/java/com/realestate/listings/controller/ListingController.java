package com.realestate.listings.controller;

import com.realestate.common.dto.ApiResponse;
import com.realestate.common.dto.PageResponse;
import com.realestate.listings.dto.*;
import com.realestate.listings.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/listings")
@RequiredArgsConstructor
@Tag(name = "Listings", description = "Property listing management")
public class ListingController {

    private final ListingService listingService;

    @GetMapping
    @Operation(summary = "Get all listings", description = "Retrieve paginated list of property listings")
    public ResponseEntity<PageResponse<ListingResponse>> getAllListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) String listingType) {

        PageResponse<ListingResponse> response = listingService.getAllListings(page, size, city, propertyType, listingType);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get listing by ID")
    public ResponseEntity<ApiResponse<ListingResponse>> getListingById(@PathVariable String id) {
        ListingResponse response = listingService.getListingById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Create new listing", description = "Create a new property listing (Landlords only)")
    public ResponseEntity<ApiResponse<ListingResponse>> createListing(@Valid @RequestBody ListingRequest request) {
        ListingResponse response = listingService.createListing(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Listing created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Update listing")
    public ResponseEntity<ApiResponse<ListingResponse>> updateListing(
            @PathVariable String id,
            @Valid @RequestBody ListingRequest request) {
        ListingResponse response = listingService.updateListing(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Listing updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Delete listing")
    public ResponseEntity<ApiResponse<Void>> deleteListing(@PathVariable String id) {
        listingService.deleteListing(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Listing deleted successfully"));
    }

    @PostMapping("/{id}/media")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    @Operation(summary = "Upload media to listing", description = "Get mock S3 pre-signed URL for media upload")
    public ResponseEntity<ApiResponse<MediaUploadResponse>> uploadMedia(
            @PathVariable String id,
            @Valid @RequestBody MediaUploadRequest request) {
        MediaUploadResponse response = listingService.uploadMedia(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Media upload URL generated"));
    }
}