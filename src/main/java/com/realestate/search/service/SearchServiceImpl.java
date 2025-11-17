package com.realestate.search.service;

import com.realestate.common.dto.PageResponse;
import com.realestate.listings.dto.ListingResponse;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.entity.ListingMedia;
import com.realestate.listings.enums.*;
import com.realestate.listings.repository.ListingRepository;
import com.realestate.search.dto.SearchCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final ListingRepository listingRepository;

    @Override
    public PageResponse<ListingResponse> searchListings(SearchCriteria criteria) {
        Specification<Listing> spec = buildSpecification(criteria);
        Pageable pageable = PageRequest.of(criteria.getPage(), criteria.getSize(), Sort.by("createdAt").descending());

        Page<Listing> listingPage = listingRepository.findAll(spec, pageable);

        return PageResponse.<ListingResponse>builder()
                .content(listingPage.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()))
                .page(listingPage.getNumber())
                .size(listingPage.getSize())
                .totalElements(listingPage.getTotalElements())
                .totalPages(listingPage.getTotalPages())
                .last(listingPage.isLast())
                .build();
    }

    private Specification<Listing> buildSpecification(SearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("status"), ListingStatus.ACTIVE));

            if (criteria.getCity() != null) {
                predicates.add(cb.equal(root.get("city"), criteria.getCity()));
            }

            if (criteria.getNeighborhood() != null) {
                predicates.add(cb.equal(root.get("neighborhood"), criteria.getNeighborhood()));
            }

            if (criteria.getPropertyType() != null) {
                predicates.add(cb.equal(root.get("propertyType"), PropertyType.valueOf(criteria.getPropertyType().toUpperCase())));
            }

            if (criteria.getListingType() != null) {
                predicates.add(cb.equal(root.get("listingType"), ListingType.valueOf(criteria.getListingType().toUpperCase())));
            }

            if (criteria.getMinBedrooms() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("bedrooms"), criteria.getMinBedrooms()));
            }

            if (criteria.getMaxBedrooms() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("bedrooms"), criteria.getMaxBedrooms()));
            }

            if (criteria.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), BigDecimal.valueOf(criteria.getMinPrice())));
            }

            if (criteria.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), BigDecimal.valueOf(criteria.getMaxPrice())));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private ListingResponse mapToResponse(Listing listing) {
        return ListingResponse.builder()
                .id(listing.getId())
                .landlordId(listing.getLandlord().getId())
                .landlordName(listing.getLandlord().getFullName())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .descriptionArabic(listing.getDescriptionArabic())
                .propertyType(listing.getPropertyType().name())
                .listingType(listing.getListingType().name())
                .status(listing.getStatus().name())
                .price(listing.getPrice())
                .currency(listing.getCurrency())
                .bedrooms(listing.getBedrooms())
                .bathrooms(listing.getBathrooms())
                .area(listing.getArea())
                .areaUnit(listing.getAreaUnit())
                .city(listing.getCity())
                .neighborhood(listing.getNeighborhood())
                .address(listing.getAddress())
                .country(listing.getCountry())
                .mediaUrls(listing.getMedia().stream().map(ListingMedia::getUrl).collect(Collectors.toList()))
                .views(listing.getViews())
                .createdAt(listing.getCreatedAt())
                .updatedAt(listing.getUpdatedAt())
                .build();
    }
}