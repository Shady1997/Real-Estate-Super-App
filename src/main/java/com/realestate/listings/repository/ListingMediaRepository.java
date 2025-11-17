package com.realestate.listings.repository;

import com.realestate.listings.entity.ListingMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ListingMediaRepository extends JpaRepository<ListingMedia, String> {
}