package com.storage.management.dto.file;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VolumeCapacityExceededResponse {

    private String message;

    private Double volumeSize;

    private Double usedSpace;

    private Double availableSpace;

    private Double uploadedFileSize;

    private Integer status;

    private LocalDateTime timestamp;
}