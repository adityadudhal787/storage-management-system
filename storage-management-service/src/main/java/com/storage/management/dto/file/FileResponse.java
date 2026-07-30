package com.storage.management.dto.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {

    private Long id;

    private String fileName;

    private String originalFileName;

    private String contentType;

    private Long fileSize;

    private String checksum;

    private String storagePath;

    private String volumeName;

    private String uploadedBy;

    private LocalDateTime uploadedAt;

    private LocalDateTime lastDownloadedAt;

    private Long downloadCount;

    private Integer version;

    private Boolean latest;

    private Long volumeId;

    private String fileGroupId;

}