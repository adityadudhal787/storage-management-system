package com.storage.management.service.impl;

import com.storage.management.config.StorageProperties;
import com.storage.management.dto.file.FileResponse;
import com.storage.management.dto.file.FileUploadResponse;
import com.storage.management.dto.file.VersionHistoryResponse;
import com.storage.management.entity.StoredFile;
import com.storage.management.entity.User;
import com.storage.management.entity.Volume;
import com.storage.management.enums.Role;
import com.storage.management.enums.VolumeStatus;
import com.storage.management.exception.InactiveVolumeException;
import com.storage.management.exception.ResourceNotFoundException;
import com.storage.management.exception.SameVolumeCopyException;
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
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.storage.management.dto.file.FileDownloadResponse;
import com.storage.management.enums.Role;

import java.io.File;
import java.io.FileInputStream;
import com.storage.management.util.PhysicalFileNameGenerator;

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
    public List<VersionHistoryResponse> getVersionHistory(Long fileId) {

        StoredFile selectedFile = storedFileRepository.findById(fileId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "File not found with id : " + fileId));

        List<StoredFile> versions =
                storedFileRepository.findByFileGroupIdOrderByVersionDesc(
                        selectedFile.getFileGroupId());

        return versions.stream()
                .map(file -> VersionHistoryResponse.builder()
                        .id(file.getId())
                        .version(file.getVersion())
                        .latest(file.getLatest())
                        .originalFileName(file.getOriginalFileName())
                        .fileSize(file.getFileSize())
                        .uploadedBy(file.getUploadedBy().getUsername())
                        .uploadedAt(file.getUploadedAt())
                        .build())
                .toList();
    }


    @Override
    public List<FileResponse> getAllFiles() {

        return storedFileRepository.findByLatestTrue()
                .stream()
                .map(FileMapper::toResponse)
                .toList();
    }

    @Override
    public List<FileResponse> getFilesByVolume(Long volumeId) {

        Volume volume = volumeRepository.findById(volumeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found."));

        User currentUser = getCurrentUser();

        List<StoredFile> files;

        if (currentUser.getRole() == Role.ADMIN) {

            files = storedFileRepository.findByVolumeAndLatestTrue(volume);

        } else {

            files = storedFileRepository.findByVolumeAndUploadedBy(volume, currentUser)
                    .stream()
                    .filter(StoredFile::getLatest)
                    .toList();
        }

        return files.stream()
                .map(FileMapper::toResponse)
                .toList();
    }

    @Override
    public void deleteFile(Long fileId) {

        StoredFile storedFile = storedFileRepository.findById(fileId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "File not found with id : " + fileId));

        deleteAllVersions(storedFile.getFileGroupId());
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

            // Google Drive Version Management
            String applicationFileName = originalFileName;

            // Get latest version only once
            // Check whether this is a new upload or a new version
            Optional<StoredFile> latestFile =
                    storedFileRepository.findByVolumeAndOriginalFileNameAndLatestTrue(
                            volume,
                            applicationFileName);

            Integer version = 1;
            String fileGroupId = UUID.randomUUID().toString();

            if (latestFile.isPresent()) {

                StoredFile previousVersion = latestFile.get();

                version = previousVersion.getVersion() + 1;

                fileGroupId = previousVersion.getFileGroupId();

                previousVersion.setLatest(false);

                storedFileRepository.save(previousVersion);
            }

            // UUID physical name
            String physicalFileName = PhysicalFileNameGenerator.generate();

            Path destination = volumeFolder.resolve(physicalFileName);

            System.out.println("Application File Name : " + applicationFileName);
            System.out.println("Physical File Name    : " + physicalFileName);
            System.out.println("Destination           : " + destination);

            byte[] originalBytes = inputStream.readAllBytes();

            String checksum = ChecksumUtil.generateChecksum(
                    new ByteArrayInputStream(originalBytes));

            byte[] encryptedBytes =
                    encryptionService.encrypt(originalBytes);

            Files.write(
                    destination,
                    encryptedBytes,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            System.out.println("STEP 1 - Before Entity");

            StoredFile storedFile = StoredFile.builder()
                    .fileName(applicationFileName)
                    .originalFileName(applicationFileName)
                    .version(version)
                    .latest(true)
                    .fileGroupId(fileGroupId)
                    .contentType(contentType)
                    .fileSize(fileSize)
                    .checksum(checksum)
                    .storagePath(volume.getPath() + "/" + physicalFileName)
                    .uploadedAt(LocalDateTime.now())
                    .downloadCount(0L)
                    .volume(volume)
                    .uploadedBy(currentUser)
                    .build();

            System.out.println("STEP 2 - Before Save");

            StoredFile savedFile =
                    storedFileRepository.save(storedFile);

            System.out.println("STEP 3 - After Save");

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
    public void deleteAllVersions(String fileGroupId) {

        User currentUser = getCurrentUser();

        List<StoredFile> versions =
                storedFileRepository.findByFileGroupIdOrderByVersionDesc(fileGroupId);

        if (versions.isEmpty()) {

            throw new ResourceNotFoundException(
                    "File not found.");

        }

        for (StoredFile storedFile : versions) {

            if (currentUser.getRole() != Role.ADMIN &&
                    !storedFile.getUploadedBy().getId().equals(currentUser.getId())) {

                continue;

            }

            Path filePath = Paths.get(
                    storageProperties.getRootPath(),
                    storedFile.getStoragePath().replace("/", File.separator)
            );

            try {

                Files.deleteIfExists(filePath);

            } catch (IOException e) {

                throw new RuntimeException(
                        "Unable to delete physical file : "
                                + filePath,
                        e
                );

            }

            storedFileRepository.delete(storedFile);

        }

        storedFileRepository.flush();

    }

    @Override
    @Transactional
    public void deleteFileVersion(Long versionId) {

        StoredFile file = storedFileRepository.findById(versionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Version not found with id : " + versionId));

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN &&
                !file.getUploadedBy().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "You are not authorized to delete this version.");

        }

        Path filePath = Paths.get(
                storageProperties.getRootPath(),
                file.getStoragePath().replace("/", File.separator)
        );

        File physicalFile = filePath.toFile();

        if (physicalFile.exists()) {

            if (!physicalFile.delete()) {

                throw new RuntimeException(
                        "Unable to delete physical file.");

            }

        }

        boolean wasLatest = Boolean.TRUE.equals(file.getLatest());

        String fileGroupId = file.getFileGroupId();

        storedFileRepository.delete(file);

        storedFileRepository.flush();

        if (wasLatest) {

            List<StoredFile> remainingVersions =
                    storedFileRepository.findByFileGroupIdOrderByVersionDesc(fileGroupId);

            if (!remainingVersions.isEmpty()) {

                StoredFile newest = remainingVersions.get(0);

                newest.setLatest(true);

                storedFileRepository.save(newest);

            }

        }

    }

    @Override
    public FileUploadResponse copyFile(
            Long fileId,
            Long targetVolumeId) {

        try {

            StoredFile sourceFile = storedFileRepository.findById(fileId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "File not found with id : " + fileId));

            Volume targetVolume = volumeRepository.findById(targetVolumeId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Target volume not found with id : " + targetVolumeId));

            if (sourceFile.getVolume().getId().equals(targetVolumeId)) {

                throw new SameVolumeCopyException(
                        "Source and target volume cannot be the same.");
            }

            if (targetVolume.getStatus() != VolumeStatus.ACTIVE) {

                throw new InactiveVolumeException(
                        "Target volume is inactive.");
            }

            long usedSpace = calculateUsedSpace(targetVolume);

            if (usedSpace + sourceFile.getFileSize() > targetVolume.getMaxSize()) {

                throw new VolumeCapacityExceededException(
                        "Target volume capacity exceeded.",
                        convertToMB(targetVolume.getMaxSize()),
                        convertToMB(usedSpace),
                        convertToMB(targetVolume.getMaxSize() - usedSpace),
                        convertToMB(sourceFile.getFileSize())
                );
            }

            /*
             * IMPORTANT
             * Copy creates a NEW document.
             * If same name exists -> Introduction (1).txt
             * Never create a version while copying.
             */
            String applicationFileName =
                    generateUniqueStoredFileName(
                            targetVolume,
                            sourceFile.getOriginalFileName());

            // New independent document
            String fileGroupId = UUID.randomUUID().toString();

            Integer version = 1;

            String physicalFileName =
                    PhysicalFileNameGenerator.generate();

            Path sourcePath = Paths.get(
                    storageProperties.getRootPath(),
                    sourceFile.getStoragePath());

            Path targetFolder = Paths.get(
                    storageProperties.getRootPath(),
                    targetVolume.getPath());

            Files.createDirectories(targetFolder);

            Path destinationPath =
                    targetFolder.resolve(physicalFileName);

            Files.copy(
                    sourcePath,
                    destinationPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            User currentUser = getCurrentUser();

            StoredFile copiedFile = StoredFile.builder()

                    .fileName(applicationFileName)

                    .originalFileName(applicationFileName)

                    .version(version)

                    .latest(true)

                    .fileGroupId(fileGroupId)

                    .contentType(sourceFile.getContentType())

                    .fileSize(sourceFile.getFileSize())

                    .checksum(sourceFile.getChecksum())

                    .storagePath(
                            targetVolume.getPath()
                                    + "/"
                                    + physicalFileName
                    )

                    .uploadedAt(LocalDateTime.now())

                    .downloadCount(0L)

                    .volume(targetVolume)

                    .uploadedBy(currentUser)

                    .build();

            StoredFile savedFile =
                    storedFileRepository.save(copiedFile);

            return FileUploadResponse.builder()

                    .fileId(savedFile.getId())

                    .fileName(savedFile.getOriginalFileName())

                    .checksum(savedFile.getChecksum())

                    .message("File copied successfully.")

                    .build();

        } catch (SameVolumeCopyException |
                 InactiveVolumeException |
                 VolumeCapacityExceededException e) {

            throw e;

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException("File copy failed.", e);
        }
    }


    @Override
    public FileUploadResponse copyVersion(
            Long versionId,
            Long targetVolumeId) {

        return copyFile(versionId, targetVolumeId);

    }
    private Optional<StoredFile> getLatestFile(
            Volume volume,
            String originalFileName) {

        return storedFileRepository
                .findByVolumeAndOriginalFileNameAndLatestTrue(
                        volume,
                        originalFileName);
    }

    private String generateUniqueStoredFileName(
            Volume volume,
            String originalFileName) {

        List<StoredFile> existingFiles =
                storedFileRepository.findByVolume(volume);

        Set<String> existingNames = existingFiles.stream()
                .map(StoredFile::getFileName)
                .collect(Collectors.toSet());

        return FileNameGenerator.generate(
                originalFileName,
                existingNames);
    }

    private Optional<StoredFile> getLatestFile(
            String fileGroupId) {

        return storedFileRepository
                .findByFileGroupIdAndLatestTrue(fileGroupId);

    }


    private Integer getNextVersion(
            String fileGroupId) {

        Optional<StoredFile> latest =
                getLatestFile(fileGroupId);

        if (latest.isPresent()) {

            return latest.get().getVersion() + 1;

        }

        return 1;

    }

    private void markOldVersionInactive(
            String fileGroupId) {

        Optional<StoredFile> latest =
                getLatestFile(fileGroupId);

        if (latest.isPresent()) {

            StoredFile file = latest.get();

            file.setLatest(false);

            storedFileRepository.save(file);

        }

    }

}