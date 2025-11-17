package com.realestate.virtualtours.service;

import com.realestate.virtualtours.dto.*;

public interface VirtualTourService {
    VirtualTourResponse createVirtualTour(String listingId, VirtualTourRequest request);
    VirtualTourResponse getVirtualTourById(String id);
}