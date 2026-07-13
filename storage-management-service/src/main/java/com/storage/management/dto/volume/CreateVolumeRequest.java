package com.storage.management.dto.volume;

import com.storage.management.enums.VolumeStatus;
import jakarta.validation.constraints.NotBlank;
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
}