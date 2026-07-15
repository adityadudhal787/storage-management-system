package com.storage.management.dto.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {

    private Long fileId;

    private String fileName;

    private String message;

    private String checksum;

    private Double volumeSize;
    private Double usedSpace;
    private Double remainingSpace;

    private Integer usedPercentage;

    private Integer remainingPercentage;
}