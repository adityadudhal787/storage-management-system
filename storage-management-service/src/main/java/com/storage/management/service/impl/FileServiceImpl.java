package com.storage.management.service.impl;

import com.storage.management.config.StorageProperties;
import com.storage.management.dto.file.FileResponse;
import com.storage.management.dto.file.FileUploadResponse;
import com.storage.management.entity.StoredFile;
import com.storage.management.entity.User;
import com.storage.management.entity.Volume;
import com.storage.management.enums.Role;
import com.storage.management.enums.VolumeStatus;
import com.storage.management.exception.ResourceNotFoundException;
import com.storage.management.exception.VolumeCapacityExceededException;
import com.storage.management.mapper.FileMapper;
import com.storage.management.repository.StoredFileRepository;
import com.storage.management.repository.UserRepository;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.service.FileService;
import com.storage.management.util.ChecksumUtil;
import com.storage.management.util.FileNameGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;
import com.storage.management.security.encryption.EncryptionService;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import com.storage.management.dto.file.FileDownloadResponse;
import com.storage.management.enums.Role;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final EncryptionService encryptionService;
    private final StorageProperties storageProperties;
    private final StoredFileRepository storedFileRepository;
    private final VolumeRepository volumeRepository;
    private final UserRepository userRepository;    @Override

    public FileUploadResponse uploadFile(Long volumeId, MultipartFile file) {

        Volume volume = volumeRepository.findById(volumeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found with id : " + volumeId));

        if (volume.getStatus() != VolumeStatus.ACTIVE) {
            throw new RuntimeException("Volume is inactive. File upload is not allowed.");
        }

        User currentUser = getCurrentUser();

        long usedSpace = calculateUsedSpace(volume);

        long uploadedFileSize = file.getSize();

        if (usedSpace + uploadedFileSize > volume.getMaxSize()) {

            long availableSpace = volume.getMaxSize() - usedSpace;

            throw new VolumeCapacityExceededException(
                    "Volume capacity exceeded.",
                    convertToMB(volume.getMaxSize()),
                    convertToMB(usedSpace),
                    convertToMB(availableSpace),
                    convertToMB(uploadedFileSize)
            );

        }

        try {

            Path volumeFolder = Paths.get(
                    storageProperties.getRootPath(),
                    volume.getPath()
            );

            Files.createDirectories(volumeFolder);

            List<StoredFile> existingFiles =
                    storedFileRepository.findByVolume(volume);

            Set<String> existingNames = existingFiles.stream()
                    .map(StoredFile::getFileName)
                    .collect(Collectors.toSet());

            String storedFileName = FileNameGenerator.generate(
                    file.getOriginalFilename(),
                    existingNames
            );
            storedFileName = storedFileName + ".enc";

            Path destination = volumeFolder.resolve(storedFileName);

// Read original file bytes
            byte[] originalBytes = file.getBytes();

// Generate checksum from ORIGINAL file
            String checksum = ChecksumUtil.generateChecksum(
                    new java.io.ByteArrayInputStream(originalBytes));

// Encrypt file bytes
            byte[] encryptedBytes = encryptionService.encrypt(originalBytes);


            Files.write(
                    destination,
                    encryptedBytes,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            StoredFile storedFile = StoredFile.builder()
                    .fileName(storedFileName)
                    .originalFileName(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .checksum(checksum)
                    .storagePath(volume.getPath() + "/" + storedFileName)
                    .uploadedAt(LocalDateTime.now())
                    .downloadCount(0L)
                    .volume(volume)
                    .uploadedBy(currentUser)
                    .build();

            StoredFile savedFile =
                    storedFileRepository.save(storedFile);

            long newUsedSpace = usedSpace + uploadedFileSize;

            long remainingSpace = volume.getMaxSize() - newUsedSpace;

            int usedPercentage =
                    (int) ((newUsedSpace * 100) / volume.getMaxSize());

            int remainingPercentage = 100 - usedPercentage;

            return FileUploadResponse.builder()
                    .fileId(savedFile.getId())
                    .fileName(savedFile.getOriginalFileName())
                    .checksum(savedFile.getChecksum())
                    .message("File uploaded successfully.")

                    .volumeSize(convertToMB(volume.getMaxSize()))
                    .usedSpace(convertToMB(newUsedSpace))
                    .remainingSpace(convertToMB(remainingSpace))

                    .usedPercentage(usedPercentage)
                    .remainingPercentage(remainingPercentage)

                    .build();

        } catch (Exception ex) {
            throw new RuntimeException("File upload failed.", ex);
        }
    }

    @Override
    public FileDownloadResponse downloadFile(Long fileId) {

        StoredFile storedFile = storedFileRepository.findById(fileId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found with id : " + fileId));

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN &&
                !storedFile.getUploadedBy().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You are not authorized to download this file.");
        }

        try {

            Path filePath = Paths.get(
                    storageProperties.getRootPath(),
                    storedFile.getStoragePath().replace("/", File.separator)
            );

            File file = filePath.toFile();
            if (!file.exists()) {
                throw new RuntimeException("Physical file not found.");
            }

// Read encrypted bytes
            byte[] encryptedBytes = Files.readAllBytes(file.toPath());

// Decrypt file
            byte[] originalBytes = encryptionService.decrypt(encryptedBytes);

// Generate checksum from ORIGINAL file
            String checksum =
                    ChecksumUtil.generateChecksum(
                            new ByteArrayInputStream(originalBytes));

            if (!checksum.equals(storedFile.getChecksum())) {
                throw new RuntimeException("File integrity verification failed.");
            }

// Update download details
            storedFile.setDownloadCount(storedFile.getDownloadCount() + 1);
            storedFile.setLastDownloadedAt(LocalDateTime.now());

            storedFileRepository.save(storedFile);

// Return original file
            return FileDownloadResponse.builder()
                    .file(originalBytes)
                    .fileName(storedFile.getOriginalFileName())
                    .contentType(storedFile.getContentType())
                    .build();
        } catch (Exception ex) {
            throw new RuntimeException("Unable to download file.", ex);
        }
    }

    @Override
    public FileResponse getFile(Long fileId) {

        StoredFile file = storedFileRepository.findById(fileId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found with id : " + fileId));

        return FileMapper.toResponse(file);
    }

    @Override
    public List<FileResponse> getAllFiles() {

        return storedFileRepository.findAll()
                .stream()
                .map(FileMapper::toResponse)
                .toList();
    }

    @Override
    public List<FileResponse> getFilesByVolume(Long volumeId) {

        Volume volume = volumeRepository.findById(volumeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found."));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User currentUser = getCurrentUser();

        List<StoredFile> files;

        if (currentUser.getRole() == Role.ADMIN) {
            files = storedFileRepository.findByVolume(volume);
        } else {
            files = storedFileRepository.findByVolumeAndUploadedBy(volume, currentUser);
        }

        return files.stream()
                .map(FileMapper::toResponse)
                .toList();
    }

    @Override
    public void deleteFile(Long fileId) {

        StoredFile storedFile = storedFileRepository.findById(fileId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found with id : " + fileId));

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN &&
                !storedFile.getUploadedBy().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You are not authorized to delete this file.");
        }

        Path filePath = Paths.get(
                storageProperties.getRootPath(),
                storedFile.getStoragePath().replace("/", File.separator)
        );

        File physicalFile = filePath.toFile();

        if (physicalFile.exists()) {

            if (!physicalFile.delete()) {
                throw new RuntimeException("Unable to delete physical file.");
            }
        }

        storedFileRepository.delete(storedFile);
    }

    private User getCurrentUser() {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));
    }

    private long calculateUsedSpace(Volume volume) {

        List<StoredFile> files = storedFileRepository.findByVolume(volume);

        return files.stream()
                .mapToLong(StoredFile::getFileSize)
                .sum();
    }

    private double convertToMB(long bytes) {

        return Math.round((bytes / (1024.0 * 1024.0)) * 100.0) / 100.0;
    }
}