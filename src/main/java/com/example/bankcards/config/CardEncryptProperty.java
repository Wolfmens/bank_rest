package com.example.bankcards.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.card.encrypt")
@Data
public class CardEncryptProperty {

    private String key;
    private String algorithm;

}
