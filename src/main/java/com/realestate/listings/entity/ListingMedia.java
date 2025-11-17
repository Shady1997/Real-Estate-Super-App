package com.realestate.listings.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "listing_media")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(nullable = false)
    private String url;

    private String mediaType;

    @Builder.Default
    private Integer displayOrder = 0;
}