package com.realestate.listings.service;

import com.realestate.common.dto.PageResponse;
import com.realestate.listings.dto.*;

public interface ListingService {
    PageResponse<ListingResponse> getAllListings(int page, int size, String city, String propertyType, String listingType);
    ListingResponse getListingById(String id);
    ListingResponse createListing(ListingRequest request);
    ListingResponse updateListing(String id, ListingRequest request);
    void deleteListing(String id);
    MediaUploadResponse uploadMedia(String id, MediaUploadRequest request);
}