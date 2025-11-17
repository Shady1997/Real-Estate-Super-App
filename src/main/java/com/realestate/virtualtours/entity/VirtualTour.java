package com.realestate.virtualtours.entity;

import com.realestate.listings.entity.Listing;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "virtual_tours")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class VirtualTour {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(nullable = false)
    private String tourUrl;

    private String thumbnailUrl;

    @Builder.Default
    private String tourType = "360_PANORAMA";

    @Builder.Default
    private Integer duration = 300;

    @Builder.Default
    private Integer views = 0;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;
}