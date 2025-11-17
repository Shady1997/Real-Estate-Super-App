package com.realestate.listings.repository;

import com.realestate.listings.entity.Listing;
import com.realestate.listings.enums.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ListingRepository extends JpaRepository<Listing, String>, JpaSpecificationExecutor<Listing> {

    Page<Listing> findByStatus(ListingStatus status, Pageable pageable);

    @Query("SELECT l FROM Listing l WHERE " +
            "(:city IS NULL OR l.city = :city) AND " +
            "(:propertyType IS NULL OR l.propertyType = :propertyType) AND " +
            "(:listingType IS NULL OR l.listingType = :listingType) AND " +
            "l.status = :status")
    Page<Listing> findByFilters(
            @Param("city") String city,
            @Param("propertyType") PropertyType propertyType,
            @Param("listingType") ListingType listingType,
            @Param("status") ListingStatus status,
            Pageable pageable
    );
}