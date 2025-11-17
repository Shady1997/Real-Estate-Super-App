package com.realestate.applications.repository;

import com.realestate.applications.entity.RentalApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalApplicationRepository extends JpaRepository<RentalApplication, String> {
    List<RentalApplication> findByListingId(String listingId);
}