package com.storage.management.repository;

import com.storage.management.entity.StoredFile;
import com.storage.management.entity.User;
import com.storage.management.entity.Volume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    Optional<StoredFile> findByChecksum(String checksum);

    List<StoredFile> findByVolume(Volume volume);

    List<StoredFile> findByUploadedBy(User user);

    List<StoredFile> findByVolumeAndUploadedBy(Volume volume, User user);

    boolean existsByStoragePath(String storagePath);

    boolean existsByVolumeAndOriginalFileName(Volume volume, String originalFileName);

    Optional<StoredFile> findByVolumeAndFileName(Volume volume, String fileName);

    List<StoredFile> findByVolumeAndOriginalFileName(Volume volume, String originalFileName);

    boolean existsByIdAndUploadedBy(Long id, User user);

    boolean existsByVolume(Volume volume);

    List<StoredFile> findByVolumeAndOriginalFileNameStartingWith(
            Volume volume,
            String originalFileName);

}