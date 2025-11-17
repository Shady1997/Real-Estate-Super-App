// MockVirtualTourService.java
package com.realestate.mock;

import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class MockVirtualTourService {

    private static final String MOCK_TOUR_BASE_URL = "https://mock-3dtours.realestate.com/";

    public String generate3DTour(String listingId) {
        String tourId = UUID.randomUUID().toString();
        return MOCK_TOUR_BASE_URL + "tours/" + tourId + "/view";
    }

    public String generateThumbnail(String listingId) {
        String tourId = UUID.randomUUID().toString();
        return MOCK_TOUR_BASE_URL + "tours/" + tourId + "/thumbnail.jpg";
    }

    public String generatePanorama(String listingId, int roomNumber) {
        return MOCK_TOUR_BASE_URL + "tours/" + listingId + "/room-" + roomNumber + ".jpg";
    }
}