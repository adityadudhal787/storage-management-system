package com.storage.management.service;

import com.storage.management.dto.file.FileDownloadResponse;
import com.storage.management.dto.file.FileResponse;
import com.storage.management.dto.file.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    FileUploadResponse uploadFile(Long volumeId, MultipartFile file);

    FileResponse getFile(Long fileId);

    List<FileResponse> getAllFiles();

    List<FileResponse> getFilesByVolume(Long volumeId);

    void deleteFile(Long fileId);

    FileDownloadResponse downloadFile(Long fileId);

    void deleteAllVersions(Long volumeId, String fileName);

    FileUploadResponse copyFile(
            Long fileId,
            Long targetVolumeId);
}