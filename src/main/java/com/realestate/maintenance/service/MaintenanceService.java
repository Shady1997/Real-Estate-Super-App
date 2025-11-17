// MaintenanceService.java
package com.realestate.maintenance.service;

import com.realestate.maintenance.dto.*;

import java.util.List;

public interface MaintenanceService {
    MaintenanceResponse createMaintenanceRequest(String listingId, MaintenanceRequest request);
    MaintenanceResponse getMaintenanceById(String id);
    MaintenanceResponse assignMaintenance(String id, MaintenanceAssignRequest request);
    MaintenanceResponse updateMaintenanceStatus(String id, MaintenanceStatusRequest request);
    List<MaintenanceResponse> getMyTickets();
}