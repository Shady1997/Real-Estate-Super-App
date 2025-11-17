package com.realestate.applications.service;

import com.realestate.applications.dto.*;
import com.realestate.applications.entity.RentalApplication;
import com.realestate.applications.repository.RentalApplicationRepository;
import com.realestate.auth.entity.User;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.exception.ResourceNotFoundException;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final RentalApplicationRepository applicationRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ApplicationResponse applyForRental(String listingId, ApplicationRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User applicant = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + listingId));

        RentalApplication application = RentalApplication.builder()
                .listing(listing)
                .applicant(applicant)
                .moveInDate(request.getMoveInDate())
                .leaseDurationMonths(request.getLeaseDurationMonths())
                .employmentStatus(request.getEmploymentStatus())
                .monthlyIncome(request.getMonthlyIncome())
                .employerName(request.getEmployerName())
                .message(request.getMessage())
                .build();

        application = applicationRepository.save(application);
        return mapToResponse(application);
    }

    @Override
    public List<ApplicationResponse> getApplicationsForListing(String listingId) {
        List<RentalApplication> applications = applicationRepository.findByListingId(listingId);
        return applications.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApplicationResponse updateApplicationStatus(String id, ApplicationStatusRequest request) {
        RentalApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));

        application.setStatus(request.getStatus());
        application.setRejectionReason(request.getRejectionReason());

        application = applicationRepository.save(application);
        return mapToResponse(application);
    }

    private ApplicationResponse mapToResponse(RentalApplication app) {
        return ApplicationResponse.builder()
                .id(app.getId())
                .listingId(app.getListing().getId())
                .listingTitle(app.getListing().getTitle())
                .applicantId(app.getApplicant().getId())
                .applicantName(app.getApplicant().getFullName())
                .applicantEmail(app.getApplicant().getEmail())
                .status(app.getStatus().name())
                .moveInDate(app.getMoveInDate())
                .leaseDurationMonths(app.getLeaseDurationMonths())
                .employmentStatus(app.getEmploymentStatus())
                .monthlyIncome(app.getMonthlyIncome())
                .employerName(app.getEmployerName())
                .message(app.getMessage())
                .rejectionReason(app.getRejectionReason())
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
}