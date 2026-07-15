package com.storage.management.exception;

public class VolumeCapacityExceededException extends RuntimeException {

    private final Double volumeSize;
    private final Double usedSpace;
    private final Double availableSpace;
    private final Double uploadedFileSize;

    public VolumeCapacityExceededException(
            String message,
            Double volumeSize,
            Double usedSpace,
            Double availableSpace,
            Double uploadedFileSize) {

        super(message);

        this.volumeSize = volumeSize;
        this.usedSpace = usedSpace;
        this.availableSpace = availableSpace;
        this.uploadedFileSize = uploadedFileSize;
    }

    public Double getVolumeSize() {
        return volumeSize;
    }

    public Double getUsedSpace() {
        return usedSpace;
    }

    public Double getAvailableSpace() {
        return availableSpace;
    }

    public Double getUploadedFileSize() {
        return uploadedFileSize;
    }
}