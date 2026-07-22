package com.storage.management.service.storage.impl;

import com.storage.management.config.StorageProperties;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.service.storage.StorageSpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@RequiredArgsConstructor
public class StorageSpaceServiceImpl implements StorageSpaceService {

    private final StorageProperties storageProperties;
    private final VolumeRepository volumeRepository;

    @Override
    public long getAvailableSpace() {

        File storageRoot = new File(storageProperties.getRootPath());

        return storageRoot.getUsableSpace();

    }

    @Override
    public long getReservedSpace() {

        Long reserved = volumeRepository.getTotalReservedSpace();

        return reserved == null ? 0 : reserved;

    }

    @Override
    public long getRemainingReservableSpace() {

        File storageRoot = new File(storageProperties.getRootPath());

        long actualFreeSpace = storageRoot.getUsableSpace();

        Long reservedSpace = volumeRepository.sumReservedSpace();

        if (reservedSpace == null) {
            reservedSpace = 0L;
        }

        return Math.max(actualFreeSpace - reservedSpace, 0);
    }

}