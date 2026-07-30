package com.storage.management.mapper;

import com.storage.management.dto.file.FileResponse;
import com.storage.management.entity.StoredFile;

public class FileMapper {

    private FileMapper() {
    }

    public static FileResponse toResponse(StoredFile file) {

        return FileResponse.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .originalFileName(file.getOriginalFileName())
                .contentType(file.getContentType())
                .fileSize(file.getFileSize())
                .checksum(file.getChecksum())
                .storagePath(file.getStoragePath())
                .volumeId(file.getVolume().getId())
                .volumeName(file.getVolume().getName())
                .uploadedBy(file.getUploadedBy().getUsername())
                .uploadedAt(file.getUploadedAt())
                .lastDownloadedAt(file.getLastDownloadedAt())
                .downloadCount(file.getDownloadCount())

                // ADD THESE
                .version(file.getVersion())
                .latest(file.getLatest())
                .fileGroupId(file.getFileGroupId())

                .build();
    }
}