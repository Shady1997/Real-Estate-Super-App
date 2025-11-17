// VirtualTourRequest.java
package com.realestate.virtualtours.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VirtualTourRequest {
    @NotBlank(message = "Tour type is required")
    private String tourType;

    private Integer duration;
}
