package com.storage.management.exception;

import lombok.Getter;

@Getter
public class InsufficientStorageException extends RuntimeException {

    private final Long requestedSizeMB;
    private final Long remainingReservableMB;

    public InsufficientStorageException(
            String message,
            Long requestedSizeMB,
            Long remainingReservableMB) {

        super(message);

        this.requestedSizeMB = requestedSizeMB;
        this.remainingReservableMB = remainingReservableMB;
    }
}