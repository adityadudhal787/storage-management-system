package com.storage.management.service.tus;

public interface TusUploadService {

    void processCompletedUpload(String uploadId) throws Exception;

}