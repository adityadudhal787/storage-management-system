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
import org.springframework.transaction.annotation.Transactional;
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

            FileUploadResponse response = saveFile(
                    volume,
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getSize(),
                    file.getInputStream(),
                    currentUser
            );

            long newUsedSpace = usedSpace + uploadedFileSize;

            long remainingSpace = volume.getMaxSize() - newUsedSpace;

            int usedPercentage =
                    (int) ((newUsedSpace * 100) / volume.getMaxSize());

            int remainingPercentage = 100 - usedPercentage;

            response.setVolumeSize(convertToMB(volume.getMaxSize()));
            response.setUsedSpace(convertToMB(newUsedSpace));
            response.setRemainingSpace(convertToMB(remainingSpace));
            response.setUsedPercentage(usedPercentage);
            response.setRemainingPercentage(remainingPercentage);

            return response;

        } catch (Exception ex) {
            throw new RuntimeException("File upload failed.", ex);
        }
    }
    public FileUploadResponse uploadTusFile(
            Long volumeId,
            String originalFileName,
            String contentType,
            long fileSize,
            InputStream inputStream) {

        try {

            System.out.println("1 - uploadTusFile entered");

            Volume volume = volumeRepository.findById(volumeId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Volume not found with id : " + volumeId));

            System.out.println("2 - Volume found");

            if (volume.getStatus() != VolumeStatus.ACTIVE) {
                throw new RuntimeException("Volume inactive");
            }

            System.out.println("3 - Volume active");

            User currentUser = getCurrentUser();

            System.out.println("4 - User found");

            long usedSpace = calculateUsedSpace(volume);

            System.out.println("5 - Used space = " + usedSpace);

            if (usedSpace + fileSize > volume.getMaxSize()) {

                System.out.println("6 - Capacity exceeded");

                throw new VolumeCapacityExceededException(
                        "Volume capacity exceeded.",
                        convertToMB(volume.getMaxSize()),
                        convertToMB(usedSpace),
                        convertToMB(volume.getMaxSize() - usedSpace),
                        convertToMB(fileSize)
                );
            }

            System.out.println("7 - Before saveFile");

            FileUploadResponse response = saveFile(
                    volume,
                    originalFileName,
                    contentType,
                    fileSize,
                    inputStream,
                    currentUser
            );

            System.out.println("8 - After saveFile");

            return response;

        } catch (Exception e) {

            System.out.println("******** uploadTusFile Exception ********");
            e.printStackTrace();

            throw e;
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
            ex.printStackTrace();   // <-- add this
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
        System.out.println("Current Username = " + username);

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
    public FileUploadResponse saveFile(
            Volume volume,
            String originalFileName,
            String contentType,
            long fileSize,
            InputStream inputStream,
            User currentUser) {

        try {

            Path volumeFolder = Paths.get(
                    storageProperties.getRootPath(),
                    volume.getPath()
            );

            Files.createDirectories(volumeFolder);

            List<StoredFile> existingFiles =
                    storedFileRepository.findByVolume(volume);

            // ************ ONLY CHANGE STARTS HERE ************
            Set<String> existingNames = existingFiles.stream()
                    .map(file -> {
                        String storedName = file.getFileName();

                        if (storedName.endsWith(".enc")) {
                            storedName = storedName.substring(0, storedName.length() - 4);
                        }

                        return storedName;
                    })
                    .collect(Collectors.toSet());

            System.out.println("Existing File Names : " + existingNames);
            // ************ ONLY CHANGE ENDS HERE ************

            String storedFileName = FileNameGenerator.generate(
                    originalFileName,
                    existingNames
            );

            storedFileName = storedFileName + ".enc";

            Path destination = volumeFolder.resolve(storedFileName);
            System.out.println("Step 1 - Destination: " + destination);

            // Read original file bytes
            byte[] originalBytes = inputStream.readAllBytes();

            System.out.println("Original Bytes Length : " + originalBytes.length);
            System.out.println("Expected File Size    : " + fileSize);
            System.out.println("InputStream Available : " + inputStream.available());

            System.out.println("Step 2 - Bytes Read: " + originalBytes.length);

            // Generate checksum
            String checksum = ChecksumUtil.generateChecksum(
                    new ByteArrayInputStream(originalBytes));

            // Encrypt file
            byte[] encryptedBytes =
                    encryptionService.encrypt(originalBytes);

            System.out.println("Step 3 - Encryption Done");

            // Write encrypted file
            Files.write(
                    destination,
                    encryptedBytes,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            System.out.println("Step 4 - File Written");

            StoredFile storedFile = StoredFile.builder()
                    .fileName(storedFileName)
                    .originalFileName(storedFileName.replace(".enc", ""))
                    .contentType(contentType)
                    .fileSize(fileSize)
                    .checksum(checksum)
                    .storagePath(volume.getPath() + "/" + storedFileName)
                    .uploadedAt(LocalDateTime.now())
                    .downloadCount(0L)
                    .volume(volume)
                    .uploadedBy(currentUser)
                    .build();

            StoredFile savedFile =
                    storedFileRepository.save(storedFile);

            System.out.println("Step 5 - Database Saved");

            return FileUploadResponse.builder()
                    .fileId(savedFile.getId())
                    .fileName(savedFile.getOriginalFileName())
                    .checksum(savedFile.getChecksum())
                    .message("File uploaded successfully.")
                    .build();

        } catch (Exception ex) {

            ex.printStackTrace();

            throw new RuntimeException("File upload failed.", ex);
        }
    }
    @Transactional
    @Override
    public void deleteAllVersions(Long volumeId, String fileName) {

        Volume volume = volumeRepository.findById(volumeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found."));

        User currentUser = getCurrentUser();

        // Extract base name and extension
        int dotIndex = fileName.lastIndexOf(".");

        String extension = "";
        String baseName = fileName;

        if (dotIndex != -1) {
            extension = fileName.substring(dotIndex);
            baseName = fileName.substring(0, dotIndex);
        }

        // Remove (1), (2), (3)... if user passes one of those
        baseName = baseName.replaceAll("\\(\\d+\\)$", "");

        List<StoredFile> files =
                storedFileRepository.findByVolume(volume);

        for (StoredFile storedFile : files) {

            String original = storedFile.getOriginalFileName();

            System.out.println("--------------------------------");
            System.out.println("DB Original : " + original);

            int fileDot = original.lastIndexOf(".");

            String currentExtension = "";
            String currentBase = original;

            if (fileDot != -1) {
                currentExtension = original.substring(fileDot);
                currentBase = original.substring(0, fileDot);
            }

            currentBase = currentBase.replaceAll("\\(\\d+\\)$", "");

            System.out.println("Current Base      : " + currentBase);
            System.out.println("Current Extension : " + currentExtension);

            System.out.println("Requested Base      : " + baseName);
            System.out.println("Requested Extension : " + extension);

            System.out.println("Base Match : " + currentBase.equals(baseName));
            System.out.println("Ext Match  : " + currentExtension.equals(extension));

            if (currentBase.equals(baseName)
                    && currentExtension.equals(extension)) {

                if (currentUser.getRole() != Role.ADMIN &&
                        !storedFile.getUploadedBy().getId().equals(currentUser.getId())) {

                    continue;
                }

                Path filePath = Paths.get(
                        storageProperties.getRootPath(),
                        storedFile.getStoragePath().replace("/", File.separator)
                );

                File physicalFile = filePath.toFile();

                if (physicalFile.exists()) {

                    if (physicalFile.delete()) {
                        System.out.println("Deleted File : " + physicalFile.getAbsolutePath());
                    } else {
                        System.out.println("Unable to delete : " + physicalFile.getAbsolutePath());
                    }
                }

                storedFileRepository.delete(storedFile);

                System.out.println("Deleted DB Record : " + storedFile.getOriginalFileName());
            }
        }
    }
}