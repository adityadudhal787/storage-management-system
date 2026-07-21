package com.storage.management.service;

import com.storage.management.dto.volume.CreateVolumeRequest;
import com.storage.management.dto.volume.VolumeResponse;

import java.util.List;

public interface VolumeService {

    VolumeResponse createVolume(CreateVolumeRequest request);

    VolumeResponse updateVolume(Long id, CreateVolumeRequest request);

    List<VolumeResponse> getAllVolumes();

    VolumeResponse getVolumeById(Long id);

    void deleteVolume(Long id);

}