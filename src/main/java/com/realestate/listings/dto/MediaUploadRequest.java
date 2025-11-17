// MediaUploadRequest.java
package com.realestate.listings.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MediaUploadRequest {
    @NotBlank(message = "File name is required")
    private String fileName;

    @NotBlank(message = "Content type is required")
    private String contentType;
}