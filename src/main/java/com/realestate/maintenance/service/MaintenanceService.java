// MaintenanceService.java
package com.realestate.maintenance.service;

import com.realestate.maintenance.dto.*;

public interface MaintenanceService {
    MaintenanceResponse createMaintenanceRequest(String listingId, MaintenanceRequest request);
    MaintenanceResponse getMaintenanceById(String id);
    MaintenanceResponse assignMaintenance(String id, MaintenanceAssignRequest request);
    MaintenanceResponse updateMaintenanceStatus(String id, MaintenanceStatusRequest request);
}