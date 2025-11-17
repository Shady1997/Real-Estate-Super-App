package com.realestate.search.service;

import com.realestate.common.dto.PageResponse;
import com.realestate.listings.dto.ListingResponse;
import com.realestate.search.dto.SearchCriteria;

public interface SearchService {
    PageResponse<ListingResponse> searchListings(SearchCriteria criteria);
}
