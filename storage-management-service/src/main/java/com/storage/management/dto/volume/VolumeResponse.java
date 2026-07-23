package com.storage.management.dto.volume;

import com.storage.management.enums.OperatingSystem;
import com.storage.management.enums.VolumeStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class VolumeResponse {

    private Long id;

    private String name;

    private String host;

    private String ipAddress;

    private String path;

    private LocalDateTime createdAt;

    private VolumeStatus status;

    private Long maxSize;

    private Long availableSize;

    private OperatingSystem operatingSystem;
}