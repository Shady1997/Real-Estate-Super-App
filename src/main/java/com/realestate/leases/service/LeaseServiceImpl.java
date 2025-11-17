package com.realestate.leases.service;

import com.realestate.auth.entity.User;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.exception.BadRequestException;
import com.realestate.common.exception.ResourceNotFoundException;
import com.realestate.leases.dto.*;
import com.realestate.leases.entity.Lease;
import com.realestate.leases.enums.LeaseStatus;
import com.realestate.leases.repository.LeaseRepository;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.repository.ListingRepository;
import com.realestate.mock.MockEsignService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LeaseServiceImpl implements LeaseService {

    private final LeaseRepository leaseRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final MockEsignService mockEsignService;

    @Override
    @Transactional
    public LeaseResponse createLease(LeaseRequest request) {
        Listing listing = listingRepository.findById(request.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        User tenant = userRepository.findById(request.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        User landlord = listing.getLandlord();

        Lease lease = Lease.builder()
                .listing(listing)
                .tenant(tenant)
                .landlord(landlord)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .monthlyRent(request.getMonthlyRent())
                .securityDeposit(request.getSecurityDeposit())
                .terms(request.getTerms())
                .status(LeaseStatus.PENDING_SIGNATURE)
                .build();

        lease = leaseRepository.save(lease);
        return mapToResponse(lease);
    }

    @Override
    public LeaseResponse getLeaseById(String id) {
        Lease lease = leaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lease not found: " + id));
        return mapToResponse(lease);
    }

    @Override
    @Transactional
    public LeaseResponse signLease(String id, LeaseSignRequest request) {
        Lease lease = leaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lease not found: " + id));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String signature = mockEsignService.generateSignature(currentUser.getFullName(), request.getSignatureData());

        if (currentUser.getId().equals(lease.getLandlord().getId())) {
            if (lease.getLandlordSigned()) {
                throw new BadRequestException("Landlord already signed");
            }
            lease.setLandlordSigned(true);
            lease.setLandlordSignedAt(LocalDateTime.now());
            lease.setLandlordSignature(signature);
        } else if (currentUser.getId().equals(lease.getTenant().getId())) {
            if (lease.getTenantSigned()) {
                throw new BadRequestException("Tenant already signed");
            }
            lease.setTenantSigned(true);
            lease.setTenantSignedAt(LocalDateTime.now());
            lease.setTenantSignature(signature);
        } else {
            throw new BadRequestException("User not authorized to sign this lease");
        }

        if (lease.getLandlordSigned() && lease.getTenantSigned()) {
            lease.setStatus(LeaseStatus.ACTIVE);
        }

        lease = leaseRepository.save(lease);
        return mapToResponse(lease);
    }

    private LeaseResponse mapToResponse(Lease lease) {
        return LeaseResponse.builder()
                .id(lease.getId())
                .listingId(lease.getListing().getId())
                .tenantId(lease.getTenant().getId())
                .tenantName(lease.getTenant().getFullName())
                .landlordId(lease.getLandlord().getId())
                .landlordName(lease.getLandlord().getFullName())
                .startDate(lease.getStartDate())
                .endDate(lease.getEndDate())
                .monthlyRent(lease.getMonthlyRent())
                .securityDeposit(lease.getSecurityDeposit())
                .status(lease.getStatus().name())
                .terms(lease.getTerms())
                .landlordSigned(lease.getLandlordSigned())
                .tenantSigned(lease.getTenantSigned())
                .landlordSignedAt(lease.getLandlordSignedAt())
                .tenantSignedAt(lease.getTenantSignedAt())
                .createdAt(lease.getCreatedAt())
                .updatedAt(lease.getUpdatedAt())
                .build();
    }
}