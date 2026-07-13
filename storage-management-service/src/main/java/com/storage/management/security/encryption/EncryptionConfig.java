package com.storage.management.security.encryption;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Getter
@Configuration
public class EncryptionConfig {

    @Value("${app.encryption.secret}")
    private String secretKey;

}