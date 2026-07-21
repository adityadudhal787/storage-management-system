package com.storage.management.service.impl;

import com.storage.management.dto.dashboard.DashboardResponse;
import com.storage.management.entity.StoredFile;
import com.storage.management.entity.Volume;
import com.storage.management.repository.StoredFileRepository;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final VolumeRepository volumeRepository;

    private final StoredFileRepository storedFileRepository;

    @Override
    public DashboardResponse getDashboardSummary() {

        long totalVolumes = volumeRepository.count();

        long totalFiles = storedFileRepository.count();

        long totalStorage = volumeRepository.findAll()
                .stream()
                .mapToLong(Volume::getMaxSize)
                .sum();

        long usedStorage = storedFileRepository.findAll()
                .stream()
                .mapToLong(StoredFile::getFileSize)
                .sum();

        long freeStorage = totalStorage - usedStorage;

        return DashboardResponse.builder()
                .totalVolumes(totalVolumes)
                .totalFiles(totalFiles)
                .totalStorage(formatSize(totalStorage))
                .usedStorage(formatSize(usedStorage))
                .freeStorage(formatSize(freeStorage))
                .build();

    }

    private String formatSize(long bytes) {

        double kb = bytes / 1024.0;
        double mb = kb / 1024.0;
        double gb = mb / 1024.0;

        if (gb >= 1) {
            return String.format("%.2f GB", gb);
        }

        if (mb >= 1) {
            return String.format("%.2f MB", mb);
        }

        if (kb >= 1) {
            return String.format("%.2f KB", kb);
        }

        return bytes + " Bytes";
    }

}