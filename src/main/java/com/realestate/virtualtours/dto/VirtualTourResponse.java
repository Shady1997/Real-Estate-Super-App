// VirtualTourResponse.java
package com.realestate.virtualtours.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VirtualTourResponse {
    private String id;
    private String listingId;
    private String tourUrl;
    private String thumbnailUrl;
    private String tourType;
    private Integer duration;
    private Integer views;
    private LocalDateTime createdAt;
}