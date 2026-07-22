package com.storage.management.exception;

public class StorageCapacityExceededException extends RuntimeException {

    private final Long requestedSizeMB;
    private final Long remainingReservableMB;

    public StorageCapacityExceededException(
            String message,
            Long requestedSizeMB,
            Long remainingReservableMB) {

        super(message);
        this.requestedSizeMB = requestedSizeMB;
        this.remainingReservableMB = remainingReservableMB;
    }

    public Long getRequestedSizeMB() {
        return requestedSizeMB;
    }

    public Long getRemainingReservableMB() {
        return remainingReservableMB;
    }
}