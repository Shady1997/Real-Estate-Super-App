package com.realestate.listings;

import com.realestate.auth.entity.User;
import com.realestate.auth.enums.UserRole;
import com.realestate.auth.repository.UserRepository;
import com.realestate.listings.dto.ListingRequest;
import com.realestate.listings.dto.ListingResponse;
import com.realestate.listings.enums.ListingType;
import com.realestate.listings.enums.PropertyType;
import com.realestate.listings.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ListingServiceTest {

    @Autowired
    private ListingService listingService;

    @Autowired
    private UserRepository userRepository;

    private User landlord;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        landlord = User.builder()
                .fullName("Landlord User")
                .email("landlord@example.com")
                .password("password")
                .role(UserRole.LANDLORD)
                .city("Riyadh")
                .country("Saudi Arabia")
                .build();
        landlord = userRepository.save(landlord);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(landlord, null, landlord.getAuthorities())
        );
    }

    @Test
    void testCreateListing() {
        ListingRequest request = new ListingRequest();
        request.setTitle("Beautiful Apartment");
        request.setDescription("Modern apartment in Riyadh");
        request.setPropertyType(PropertyType.APARTMENT);
        request.setListingType(ListingType.RENT);
        request.setPrice(BigDecimal.valueOf(5000));
        request.setCurrency("SAR");
        request.setBedrooms(3);
        request.setBathrooms(2);
        request.setArea(BigDecimal.valueOf(150));
        request.setAreaUnit("sqm");
        request.setCity("Riyadh");
        request.setCountry("Saudi Arabia");

        ListingResponse response = listingService.createListing(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Beautiful Apartment", response.getTitle());
        assertEquals("APARTMENT", response.getPropertyType());
        assertEquals(landlord.getId(), response.getLandlordId());
    }
}