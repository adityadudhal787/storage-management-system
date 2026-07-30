package com.storage.management.service;

import com.storage.management.dto.file.FileDownloadResponse;
import com.storage.management.dto.file.FileResponse;
import com.storage.management.dto.file.FileUploadResponse;
import com.storage.management.dto.file.VersionHistoryResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    FileUploadResponse uploadFile(Long volumeId, MultipartFile file);

    FileResponse getFile(Long fileId);

    List<FileResponse> getAllFiles();

    List<FileResponse> getFilesByVolume(Long volumeId);

    void deleteFile(Long fileId);

    FileDownloadResponse downloadFile(Long fileId);

    void deleteAllVersions(String fileGroupId);

    FileUploadResponse copyFile(
            Long fileId,
            Long targetVolumeId);

    List<VersionHistoryResponse> getVersionHistory(
            Long fileId);

    void deleteFileVersion(Long versionId);

    FileUploadResponse copyVersion(
            Long versionId,
            Long targetVolumeId);

}