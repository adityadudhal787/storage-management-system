package com.storage.management.dto.file;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VersionHistoryResponse {

    private Long id;

    private Integer version;

    private Boolean latest;

    private String originalFileName;

    private Long fileSize;

    private String uploadedBy;

    private LocalDateTime uploadedAt;

}