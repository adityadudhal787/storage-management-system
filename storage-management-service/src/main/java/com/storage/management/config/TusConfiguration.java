package com.storage.management.config;

import lombok.RequiredArgsConstructor;
import me.desair.tus.server.TusFileUploadService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class TusConfiguration {

    private final StorageProperties storageProperties;

    @Bean
    public TusFileUploadService tusFileUploadService() {

        TusFileUploadService service = new TusFileUploadService();

        service.withStoragePath(storageProperties.getRootPath())
                .withUploadUri("/api/v1/tus");

        return service;
    }
}