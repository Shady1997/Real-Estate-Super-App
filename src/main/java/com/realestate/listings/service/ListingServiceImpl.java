package com.realestate.listings.service;

import com.realestate.auth.entity.User;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.dto.PageResponse;
import com.realestate.common.exception.ResourceNotFoundException;
import com.realestate.listings.dto.*;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.entity.ListingMedia;
import com.realestate.listings.enums.*;
import com.realestate.listings.repository.ListingRepository;
import com.realestate.mock.MockS3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ListingServiceImpl implements ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final MockS3Service mockS3Service;

    @Override
    public PageResponse<ListingResponse> getAllListings(int page, int size, String city, String propertyType, String listingType) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Listing> listingPage;

        if (city != null || propertyType != null || listingType != null) {
            PropertyType propType = propertyType != null ? PropertyType.valueOf(propertyType.toUpperCase()) : null;
            ListingType listType = listingType != null ? ListingType.valueOf(listingType.toUpperCase()) : null;
            listingPage = listingRepository.findByFilters(city, propType, listType, ListingStatus.ACTIVE, pageable);
        } else {
            listingPage = listingRepository.findByStatus(ListingStatus.ACTIVE, pageable);
        }

        return PageResponse.<ListingResponse>builder()
                .content(listingPage.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()))
                .page(listingPage.getNumber())
                .size(listingPage.getSize())
                .totalElements(listingPage.getTotalElements())
                .totalPages(listingPage.getTotalPages())
                .last(listingPage.isLast())
                .build();
    }

    @Override
    @Transactional
    public ListingResponse getListingById(String id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + id));

        listing.setViews(listing.getViews() + 1);
        listingRepository.save(listing);

        return mapToResponse(listing);
    }

    @Override
    @Transactional
    public ListingResponse createListing(ListingRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User landlord = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Listing listing = Listing.builder()
                .landlord(landlord)
                .title(request.getTitle())
                .description(request.getDescription())
                .descriptionArabic(request.getDescriptionArabic())
                .propertyType(request.getPropertyType())
                .listingType(request.getListingType())
                .price(request.getPrice())
                .currency(request.getCurrency())
                .bedrooms(request.getBedrooms())
                .bathrooms(request.getBathrooms())
                .area(request.getArea())
                .areaUnit(request.getAreaUnit())
                .city(request.getCity())
                .neighborhood(request.getNeighborhood())
                .address(request.getAddress())
                .country(request.getCountry())
                .build();

        listing = listingRepository.save(listing);
        return mapToResponse(listing);
    }

    @Override
    @Transactional
    public ListingResponse updateListing(String id, ListingRequest request) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + id));

        listing.setTitle(request.getTitle());
        listing.setDescription(request.getDescription());
        listing.setDescriptionArabic(request.getDescriptionArabic());
        listing.setPropertyType(request.getPropertyType());
        listing.setListingType(request.getListingType());
        listing.setPrice(request.getPrice());
        listing.setCurrency(request.getCurrency());
        listing.setBedrooms(request.getBedrooms());
        listing.setBathrooms(request.getBathrooms());
        listing.setArea(request.getArea());
        listing.setAreaUnit(request.getAreaUnit());
        listing.setCity(request.getCity());
        listing.setNeighborhood(request.getNeighborhood());
        listing.setAddress(request.getAddress());
        listing.setCountry(request.getCountry());

        listing = listingRepository.save(listing);
        return mapToResponse(listing);
    }

    @Override
    @Transactional
    public void deleteListing(String id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + id));
        listing.setStatus(ListingStatus.INACTIVE);
        listingRepository.save(listing);
    }

    @Override
    @Transactional
    public MediaUploadResponse uploadMedia(String id, MediaUploadRequest request) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + id));

        String mockUrl = mockS3Service.generatePresignedUrl(request.getFileName(), request.getContentType());

        ListingMedia media = ListingMedia.builder()
                .listing(listing)
                .url(mockUrl)
                .mediaType(request.getContentType())
                .displayOrder(listing.getMedia().size())
                .build();

        listing.getMedia().add(media);
        listingRepository.save(listing);

        return MediaUploadResponse.builder()
                .uploadUrl(mockUrl)
                .mediaId(media.getId())
                .expiresIn(3600)
                .build();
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