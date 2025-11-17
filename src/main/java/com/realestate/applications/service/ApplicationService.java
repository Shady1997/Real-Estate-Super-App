package com.realestate.applications.service;

import com.realestate.applications.dto.*;
import java.util.List;

public interface ApplicationService {
    ApplicationResponse applyForRental(String listingId, ApplicationRequest request);
    List<ApplicationResponse> getApplicationsForListing(String listingId);
    ApplicationResponse updateApplicationStatus(String id, ApplicationStatusRequest request);
}