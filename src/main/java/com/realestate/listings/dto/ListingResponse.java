// ListingResponse.java
package com.realestate.listings.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ListingResponse {
    private String id;
    private String landlordId;
    private String landlordName;
    private String title;
    private String description;
    private String descriptionArabic;
    private String propertyType;
    private String listingType;
    private String status;
    private BigDecimal price;
    private String currency;
    private Integer bedrooms;
    private Integer bathrooms;
    private BigDecimal area;
    private String areaUnit;
    private String city;
    private String neighborhood;
    private String address;
    private String country;
    private List<String> mediaUrls;
    private Integer views;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}