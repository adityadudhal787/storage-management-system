package com.storage.management.mapper;

import com.storage.management.dto.volume.VolumeResponse;
import com.storage.management.entity.Volume;

public class VolumeMapper {

    private VolumeMapper() {
    }

    public static VolumeResponse toResponse(Volume volume) {

        return VolumeResponse.builder()
                .id(volume.getId())
                .name(volume.getName())
                .host(volume.getHost())
                .ipAddress(volume.getIpAddress())
                .path(volume.getPath())
                .status(volume.getStatus())
                .maxSize(volume.getMaxSize() / (1024 * 1024))
                .operatingSystem(volume.getOperatingSystem())
                .createdAt(volume.getCreatedAt())
                .build();
    }
}