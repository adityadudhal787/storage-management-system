package com.storage.management.entity;

import com.storage.management.enums.OperatingSystem;
import com.storage.management.enums.VolumeStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "volumes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Volume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100,unique = true)
    private String name;

    @Column(name = "host", nullable = false, length = 100)
    private String host;

    @Column(name = "ip_address", nullable = false, length = 50)
    private String ipAddress;

    @Column(name = "path", nullable = false, unique = true)
    private String path;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VolumeStatus status;

    @Column(nullable = false)
    private Long maxSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperatingSystem operatingSystem;
}
