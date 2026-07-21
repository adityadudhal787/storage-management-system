package com.storage.management.service.impl;

import com.storage.management.config.StorageProperties;
import com.storage.management.dto.volume.CreateVolumeRequest;
import com.storage.management.dto.volume.VolumeResponse;
import com.storage.management.entity.Volume;
import com.storage.management.exception.ResourceAlreadyExistsException;
import com.storage.management.exception.ResourceNotFoundException;
import com.storage.management.mapper.VolumeMapper;
import com.storage.management.repository.StoredFileRepository;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.service.VolumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VolumeServiceImpl implements VolumeService {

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

                // User enters MB → store bytes in DB
                .maxSize(request.getMaxSize() * 1024 * 1024)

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

        // Check duplicate name (only if changed)
        if (!volume.getName().equals(request.getName())
                && volumeRepository.existsByName(request.getName())) {

            throw new ResourceAlreadyExistsException(
                    "Volume name already exists.");
        }

        // Check duplicate path (only if changed)
        if (!volume.getPath().equals(request.getPath())
                && volumeRepository.existsByPath(request.getPath())) {

            throw new ResourceAlreadyExistsException(
                    "Volume path already exists.");
        }

        volume.setName(request.getName());
        volume.setHost(request.getHost());
        volume.setIpAddress(request.getIpAddress());
        volume.setPath(request.getPath());
        volume.setStatus(request.getStatus());

        // Store in bytes (same logic as create)
        volume.setMaxSize(request.getMaxSize() * 1024 * 1024);

        volume.setOperatingSystem(request.getOperatingSystem());

        Volume updatedVolume = volumeRepository.save(volume);

        return VolumeMapper.toResponse(updatedVolume);
    }

    @Override
    public List<VolumeResponse> getAllVolumes() {

        return volumeRepository.findAll()
                .stream()
                .map(VolumeMapper::toResponse)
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