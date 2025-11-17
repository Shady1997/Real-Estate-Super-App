package com.realestate.listings;

import com.realestate.auth.entity.User;
import com.realestate.auth.enums.UserRole;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.util.JwtUtil;
import com.realestate.listings.dto.ListingRequest;
import com.realestate.listings.enums.ListingType;
import com.realestate.listings.enums.PropertyType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ListingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String token;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User landlord = User.builder()
                .fullName("Landlord User")
                .email("landlord@example.com")
                .password(passwordEncoder.encode("password"))
                .role(UserRole.LANDLORD)
                .city("Riyadh")
                .country("Saudi Arabia")
                .enabled(true)
                .build();
        landlord = userRepository.save(landlord);

        token = jwtUtil.generateToken(landlord);
    }

    @Test
    void testGetAllListingsWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/v1/listings"))
                .andExpect(status().isOk());
    }

    @Test
    void testCreateListingWithAuth() throws Exception {
        ListingRequest request = new ListingRequest();
        request.setTitle("Test Listing");
        request.setDescription("Test Description");
        request.setPropertyType(PropertyType.APARTMENT);
        request.setListingType(ListingType.RENT);
        request.setPrice(BigDecimal.valueOf(5000));
        request.setCurrency("SAR");
        request.setBedrooms(3);
        request.setBathrooms(2);
        request.setCity("Riyadh");
        request.setCountry("Saudi Arabia");

        mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Test Listing"));
    }

    @Test
    void testCreateListingWithoutAuth() throws Exception {
        ListingRequest request = new ListingRequest();
        request.setTitle("Test Listing");
        request.setDescription("Test Description");
        request.setPropertyType(PropertyType.APARTMENT);
        request.setListingType(ListingType.RENT);
        request.setPrice(BigDecimal.valueOf(5000));
        request.setCurrency("SAR");
        request.setCity("Riyadh");
        request.setCountry("Saudi Arabia");

        mockMvc.perform(post("/api/v1/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}