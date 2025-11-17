// MaintenanceServiceImpl.java
package com.realestate.maintenance.service;

import com.realestate.auth.entity.User;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.exception.ResourceNotFoundException;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.repository.ListingRepository;
import com.realestate.maintenance.dto.*;
import com.realestate.maintenance.entity.MaintenanceTicket;
import com.realestate.maintenance.enums.MaintenanceStatus;
import com.realestate.maintenance.repository.MaintenanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public MaintenanceResponse createMaintenanceRequest(String listingId, MaintenanceRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User reporter = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        MaintenanceTicket ticket = MaintenanceTicket.builder()
                .listing(listing)
                .reportedBy(reporter)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .category(request.getCategory())
                .build();

        ticket = maintenanceRepository.save(ticket);
        return mapToResponse(ticket);
    }

    @Override
    public MaintenanceResponse getMaintenanceById(String id) {
        MaintenanceTicket ticket = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance ticket not found"));
        return mapToResponse(ticket);
    }

    @Override
    @Transactional
    public MaintenanceResponse assignMaintenance(String id, MaintenanceAssignRequest request) {
        MaintenanceTicket ticket = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance ticket not found"));

        User assignee = userRepository.findById(request.getAssignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));

        ticket.setAssignedTo(assignee);
        ticket.setStatus(MaintenanceStatus.IN_PROGRESS);

        ticket = maintenanceRepository.save(ticket);
        return mapToResponse(ticket);
    }

    @Override
    @Transactional
    public MaintenanceResponse updateMaintenanceStatus(String id, MaintenanceStatusRequest request) {
        MaintenanceTicket ticket = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance ticket not found"));

        ticket.setStatus(request.getStatus());
        if (request.getStatus() == MaintenanceStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
        }

        ticket = maintenanceRepository.save(ticket);
        return mapToResponse(ticket);
    }

    private MaintenanceResponse mapToResponse(MaintenanceTicket ticket) {
        return MaintenanceResponse.builder()
                .id(ticket.getId())
                .listingId(ticket.getListing().getId())
                .reportedById(ticket.getReportedBy().getId())
                .reportedByName(ticket.getReportedBy().getFullName())
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null)
                .assignedToName(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : null)
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus().name())
                .priority(ticket.getPriority().name())
                .category(ticket.getCategory())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .build();
    }
    @Override
    public List<MaintenanceResponse> getMyTickets() {
        String currentUserId = getCurrentUserId();
        List<MaintenanceTicket> tickets = maintenanceRepository.findByReportedByIdOrAssignedToId(
                currentUserId, currentUserId
        );
        return tickets.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName(); // or get from JWT
    }
}