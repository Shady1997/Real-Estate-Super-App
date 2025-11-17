package com.realestate.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT Configuration Properties
 * This class is optional and can be used for more structured JWT configuration
 */
@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {

    private String secret;
    private long expiration;
    private long refreshExpiration;

    // Optional: You can add more JWT-related configurations here
    private String issuer = "realestate-api";
    private String audience = "realestate-users";
}