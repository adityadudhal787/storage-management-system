package com.storage.management.dto.volume;

import com.storage.management.enums.OperatingSystem;
import com.storage.management.enums.VolumeStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateVolumeRequest {

    @NotBlank(message = "Volume name is required")
    private String name;

    @NotBlank(message = "Host is required")
    private String host;

    @NotBlank(message = "IP Address is required")
    private String ipAddress;

    @NotBlank(message = "Path is required")
    private String path;

    private VolumeStatus status;

    @NotNull(message = "Volume size is required.")
    @Positive(message = "Volume size must be greater than zero.")
    private Long maxSize;

    @NotNull(message = "Operating System is required.")
    private OperatingSystem operatingSystem;
}