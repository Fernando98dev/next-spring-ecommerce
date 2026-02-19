package com.fernando.backend.tesloshop.backend_tesloshop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "paypal")
@Data
public class PaypalConfig {
    private String clientId;
    private String clientSecret;
    private String mode;
}
