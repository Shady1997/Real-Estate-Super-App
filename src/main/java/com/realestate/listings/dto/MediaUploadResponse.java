// MediaUploadResponse.java
package com.realestate.listings.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MediaUploadResponse {
    private String uploadUrl;
    private String mediaId;
    private Integer expiresIn;
}