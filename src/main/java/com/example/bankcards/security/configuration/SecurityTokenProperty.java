package com.example.bankcards.security.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "app.security")
@Data
public class SecurityTokenProperty {

    private String secret;
    private Duration expiration;
}
