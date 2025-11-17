// SearchController.java
package com.realestate.search.controller;

import com.realestate.common.dto.PageResponse;
import com.realestate.listings.dto.ListingResponse;
import com.realestate.search.dto.SearchCriteria;
import com.realestate.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Property search with filters")
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    @Operation(summary = "Search listings", description = "Search with price, bedrooms, type filters")
    public ResponseEntity<PageResponse<ListingResponse>> searchListings(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String neighborhood,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) String listingType,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Integer maxBedrooms,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        SearchCriteria criteria = SearchCriteria.builder()
                .city(city)
                .neighborhood(neighborhood)
                .propertyType(propertyType)
                .listingType(listingType)
                .minBedrooms(minBedrooms)
                .maxBedrooms(maxBedrooms)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .page(page)
                .size(size)
                .build();

        PageResponse<ListingResponse> response = searchService.searchListings(criteria);
        return ResponseEntity.ok(response);
    }
}
