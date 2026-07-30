package com.storage.management.repository;

import com.storage.management.entity.StoredFile;
import com.storage.management.entity.User;
import com.storage.management.entity.Volume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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
    @Query("""
       SELECT COALESCE(SUM(f.fileSize),0)
       FROM StoredFile f
       WHERE f.volume = :volume
       """)
    Long getUsedSpaceByVolume(@Param("volume") Volume volume);

    Optional<StoredFile> findByVolumeAndOriginalFileNameAndLatestTrue(
            Volume volume,
            String originalFileName);

Optional<StoredFile> findByFileGroupIdAndLatestTrue(String fileGroupId);


//    List<StoredFile> findByVolumeAndOriginalFileNameOrderByVersionDesc(
//            Volume volume,
//            String originalFileName);


    List<StoredFile> findByLatestTrue();

    List<StoredFile> findByVolumeAndLatestTrue(
            Volume volume);

    List<StoredFile> findByFileGroupIdOrderByVersionDesc(String fileGroupId);

}