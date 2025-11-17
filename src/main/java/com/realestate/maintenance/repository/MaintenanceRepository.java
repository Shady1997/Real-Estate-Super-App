// MaintenanceRepository.java
package com.realestate.maintenance.repository;

import com.realestate.maintenance.entity.MaintenanceTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<MaintenanceTicket, String> {
    List<MaintenanceTicket> findByReportedByIdOrAssignedToId(String reportedById, String assignedToId);
}