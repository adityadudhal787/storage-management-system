package com.storage.management.controller;

import com.storage.management.dto.file.*;
import com.storage.management.service.FileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/files")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse uploadFile(
            @RequestParam("volumeId") Long volumeId,
            @RequestParam("file") MultipartFile file) {

        return fileService.uploadFile(volumeId, file);
    }

    @GetMapping("/{fileId}")
    public FileResponse getFile(@PathVariable Long fileId) {
        return fileService.getFile(fileId);
    }

    @GetMapping
    public List<FileResponse> getAllFiles() {
        return fileService.getAllFiles();
    }

    @GetMapping("/volume/{volumeId}")
    public List<FileResponse> getFilesByVolume(@PathVariable Long volumeId) {
        return fileService.getFilesByVolume(volumeId);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<String> deleteFile(@PathVariable Long fileId) {

        fileService.deleteFile(fileId);

        return ResponseEntity.ok("File deleted successfully.");
    }

    @GetMapping("/{fileId}/versions")
    public List<VersionHistoryResponse> getVersionHistory(
            @PathVariable Long fileId) {

        return fileService.getVersionHistory(fileId);

    }

    @DeleteMapping("/versions/{versionId}")
    public ResponseEntity<String> deleteVersion(
            @PathVariable Long versionId) {

        fileService.deleteFileVersion(versionId);

        return ResponseEntity.ok(
                "Version deleted successfully.");

    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long fileId) {

        FileDownloadResponse response =
                fileService.downloadFile(fileId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + response.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(response.getContentType()))
                .body(response.getFile());
    }

    @DeleteMapping("/all-versions/{fileGroupId}")
    public ResponseEntity<String> deleteAllVersions(
            @PathVariable String fileGroupId) {

        fileService.deleteAllVersions(fileGroupId);

        return ResponseEntity.ok("All versions deleted successfully.");
    }

    @PostMapping("/{fileId}/copy")
    public FileUploadResponse copyFile(

            @PathVariable Long fileId,

            @RequestBody CopyFileRequest request) {

        return fileService.copyFile(
                fileId,
                request.getTargetVolumeId());

    }
    @PostMapping("/versions/{versionId}/copy")
    public FileUploadResponse copyVersion(

            @PathVariable Long versionId,

            @RequestBody CopyFileRequest request) {

        return fileService.copyVersion(
                versionId,
                request.getTargetVolumeId());

    }

}