package com.realestate.virtualtours.repository;

import com.realestate.virtualtours.entity.VirtualTour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VirtualTourRepository extends JpaRepository<VirtualTour, String> {
}