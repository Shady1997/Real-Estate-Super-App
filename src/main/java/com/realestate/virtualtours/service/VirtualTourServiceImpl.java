package com.realestate.virtualtours.service;

import com.realestate.common.exception.ResourceNotFoundException;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.repository.ListingRepository;
import com.realestate.mock.MockVirtualTourService;
import com.realestate.virtualtours.dto.*;
import com.realestate.virtualtours.entity.VirtualTour;
import com.realestate.virtualtours.repository.VirtualTourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VirtualTourServiceImpl implements VirtualTourService {

    private final VirtualTourRepository virtualTourRepository;
    private final ListingRepository listingRepository;
    private final MockVirtualTourService mockVirtualTourService;

    @Override
    @Transactional
    public VirtualTourResponse createVirtualTour(String listingId, VirtualTourRequest request) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + listingId));

        String tourUrl = mockVirtualTourService.generate3DTour(listingId);
        String thumbnailUrl = mockVirtualTourService.generateThumbnail(listingId);

        VirtualTour tour = VirtualTour.builder()
                .listing(listing)
                .tourUrl(tourUrl)
                .thumbnailUrl(thumbnailUrl)
                .tourType(request.getTourType())
                .duration(request.getDuration())
                .build();

        tour = virtualTourRepository.save(tour);

        return mapToResponse(tour);
    }

    @Override
    @Transactional
    public VirtualTourResponse getVirtualTourById(String id) {
        VirtualTour tour = virtualTourRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Virtual tour not found: " + id));

        tour.setViews(tour.getViews() + 1);
        virtualTourRepository.save(tour);

        return mapToResponse(tour);
    }

    private VirtualTourResponse mapToResponse(VirtualTour tour) {
        return VirtualTourResponse.builder()
                .id(tour.getId())
                .listingId(tour.getListing().getId())
                .tourUrl(tour.getTourUrl())
                .thumbnailUrl(tour.getThumbnailUrl())
                .tourType(tour.getTourType())
                .duration(tour.getDuration())
                .views(tour.getViews())
                .createdAt(tour.getCreatedAt())
                .build();
    }
}