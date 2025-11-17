// SearchCriteria.java
package com.realestate.search.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchCriteria {
    private String city;
    private String neighborhood;
    private String propertyType;
    private String listingType;
    private Integer minBedrooms;
    private Integer maxBedrooms;
    private Double minPrice;
    private Double maxPrice;
    private int page;
    private int size;
}