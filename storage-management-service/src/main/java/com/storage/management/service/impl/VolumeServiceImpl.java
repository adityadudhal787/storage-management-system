package com.storage.management.service.impl;

import com.storage.management.dto.volume.CreateVolumeRequest;
import com.storage.management.dto.volume.VolumeResponse;
import com.storage.management.entity.Volume;
import com.storage.management.exception.ResourceAlreadyExistsException;
import com.storage.management.exception.ResourceNotFoundException;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.service.VolumeService;
import com.storage.management.mapper.VolumeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VolumeServiceImpl implements VolumeService {

    private final VolumeRepository volumeRepository;

    @Override
    public VolumeResponse createVolume(CreateVolumeRequest request) {

        if (volumeRepository.existsByPath(request.getPath())) {
            throw new ResourceAlreadyExistsException("Volume path already exists.");
        }

        File folder = new File(request.getPath());

        if (!folder.exists()) {
            folder.mkdirs();
        }

        Volume volume = Volume.builder()
                .name(request.getName())
                .host(request.getHost())
                .ipAddress(request.getIpAddress())
                .path(request.getPath())
                .build();

        Volume savedVolume = volumeRepository.save(volume);

        return VolumeMapper.toResponse(savedVolume);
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

        volumeRepository.delete(volume);
    }

}