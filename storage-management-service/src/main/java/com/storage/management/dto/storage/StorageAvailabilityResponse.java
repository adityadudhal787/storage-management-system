package com.storage.management.dto.storage;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class StorageAvailabilityResponse {

    private String message;

    private Long requestedSizeMB;

    private Long remainingReservableMB;

    private Integer status;

    private LocalDateTime timestamp;
}