package com.storage.management.service.impl;

import com.storage.management.config.StorageProperties;
import com.storage.management.dto.volume.CreateVolumeRequest;
import com.storage.management.dto.volume.VolumeResponse;
import com.storage.management.entity.Volume;
import com.storage.management.exception.InsufficientStorageException;
import com.storage.management.exception.ResourceAlreadyExistsException;
import com.storage.management.exception.ResourceNotFoundException;
import com.storage.management.exception.StorageCapacityExceededException;
import com.storage.management.mapper.VolumeMapper;
import com.storage.management.repository.StoredFileRepository;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.service.VolumeService;
import com.storage.management.service.storage.StorageSpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VolumeServiceImpl implements VolumeService {

    private final StorageSpaceService storageSpaceService;

    private final VolumeRepository volumeRepository;

    private final StorageProperties storageProperties;

    private final StoredFileRepository storedFileRepository;

    @Override
    public VolumeResponse createVolume(CreateVolumeRequest request) {

        if (volumeRepository.existsByName(request.getName())) {
            throw new ResourceAlreadyExistsException("Volume name already exists.");
        }

        if (volumeRepository.existsByPath(request.getPath())) {
            throw new ResourceAlreadyExistsException("Volume path already exists.");
        }

        long requestedBytes = request.getMaxSize() * 1024 * 1024;

        long remainingReservable =
                storageSpaceService.getRemainingReservableSpace();

        if (requestedBytes > remainingReservable) {

            throw new InsufficientStorageException(
                    "Not enough storage available.",
                    request.getMaxSize(),
                    remainingReservable / (1024 * 1024)
            );
        }

        Path folderPath = Paths.get(
                storageProperties.getRootPath(),
                request.getPath()
        );

        File folder = folderPath.toFile();

        if (!folder.exists()) {
            folder.mkdirs();
        }

        Volume volume = Volume.builder()
                .name(request.getName())
                .host(request.getHost())
                .ipAddress(request.getIpAddress())
                .path(request.getPath())
                .status(request.getStatus())
                .maxSize(requestedBytes)
                .operatingSystem(request.getOperatingSystem())
                .build();

        Volume savedVolume = volumeRepository.save(volume);

        return VolumeMapper.toResponse(savedVolume);
    }

    @Override
    public VolumeResponse updateVolume(Long id, CreateVolumeRequest request) {

        Volume volume = volumeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found with id : " + id));

        // Duplicate Name
        if (!volume.getName().equals(request.getName())
                && volumeRepository.existsByName(request.getName())) {

            throw new ResourceAlreadyExistsException(
                    "Volume name already exists.");
        }

        // Duplicate Path
        if (!volume.getPath().equals(request.getPath())
                && volumeRepository.existsByPath(request.getPath())) {

            throw new ResourceAlreadyExistsException(
                    "Volume path already exists.");
        }

        // Save old size BEFORE updating
        long oldSize = volume.getMaxSize();

        long newSize = request.getMaxSize() * 1024 * 1024;

        // Only check when increasing volume size
        if (newSize > oldSize) {

            long extraRequired = newSize - oldSize;

            long remainingReservable =
                    storageSpaceService.getRemainingReservableSpace();

            if (extraRequired > remainingReservable) {
                throw new InsufficientStorageException(
                        "Not enough storage available.",
                        request.getMaxSize(),
                        remainingReservable / (1024 * 1024)
                );

            }
        }

        // Update fields AFTER validation
        volume.setName(request.getName());
        volume.setHost(request.getHost());
        volume.setIpAddress(request.getIpAddress());
        volume.setPath(request.getPath());
        volume.setStatus(request.getStatus());
        volume.setMaxSize(newSize);
        volume.setOperatingSystem(request.getOperatingSystem());

        Volume updatedVolume = volumeRepository.save(volume);

        return VolumeMapper.toResponse(updatedVolume);
    }

    @Override
    public List<VolumeResponse> getAllVolumes() {

        return volumeRepository.findAll()
                .stream()
                .map(volume -> {

                    Long usedSpace =
                            storedFileRepository.getUsedSpaceByVolume(volume);

                    Long availableSpace =
                            volume.getMaxSize() - usedSpace;

                    return VolumeResponse.builder()
                            .id(volume.getId())
                            .name(volume.getName())
                            .host(volume.getHost())
                            .ipAddress(volume.getIpAddress())
                            .path(volume.getPath())
                            .status(volume.getStatus())
                            .maxSize(volume.getMaxSize() / (1024 * 1024))
                            .availableSize(availableSpace / (1024 * 1024))
                            .operatingSystem(volume.getOperatingSystem())
                            .createdAt(volume.getCreatedAt())
                            .build();

                })
                .toList();
    }
    
    @Override
    public VolumeResponse getVolumeById(Long id) {

        Volume volume = volumeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found with id : " + id));

        return VolumeMapper.toResponse(volume);
    }

    @Override
    public void deleteVolume(Long id) {

        Volume volume = volumeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Volume not found with id : " + id));

        if (storedFileRepository.existsByVolume(volume)) {
            throw new RuntimeException(
                    "Cannot delete volume because it contains files.");
        }

        File folder = new File(volume.getPath());

        if (folder.exists()) {

            File[] files = folder.listFiles();

            if (files != null && files.length > 0) {
                throw new RuntimeException(
                        "Cannot delete volume because folder is not empty.");
            }

            if (!folder.delete()) {
                throw new RuntimeException(
                        "Unable to delete physical volume folder.");
            }
        }

        volumeRepository.delete(volume);
    }
}