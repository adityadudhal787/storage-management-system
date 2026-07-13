package com.storage.management.repository;

import com.storage.management.entity.Volume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VolumeRepository extends JpaRepository<Volume, Long> {

    Optional<Volume> findByPath(String path);

    boolean existsByPath(String path);

    boolean existsByName(String name);


}