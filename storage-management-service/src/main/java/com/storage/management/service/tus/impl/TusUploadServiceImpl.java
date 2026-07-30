package com.storage.management.service.tus.impl;

import com.storage.management.repository.UserRepository;
import com.storage.management.repository.VolumeRepository;
import com.storage.management.security.jwt.JwtService;
import com.storage.management.service.impl.FileServiceImpl;
import com.storage.management.service.tus.TusUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.desair.tus.server.TusFileUploadService;
import me.desair.tus.server.upload.UploadInfo;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class TusUploadServiceImpl implements TusUploadService {

    private final TusFileUploadService tusFileUploadService;
    private final FileServiceImpl fileService;
    private final VolumeRepository volumeRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public void processCompletedUpload(String uploadUri) throws Exception {

        UploadInfo uploadInfo = tusFileUploadService.getUploadInfo(uploadUri);


        InputStream inputStream = tusFileUploadService.getUploadedBytes(uploadUri);


        String volumeIdValue = uploadInfo.getMetadata().get("volumeId");
        String fileName = uploadInfo.getMetadata().get("filename");
        String contentType = uploadInfo.getMetadata().get("contentType");


        if (volumeIdValue == null) {
            throw new RuntimeException("volumeId metadata is missing.");
        }

        Long volumeId = Long.parseLong(volumeIdValue);

        // Save encrypted file
        fileService.uploadTusFile(
                volumeId,
                fileName,
                contentType,
                uploadInfo.getLength(),
                inputStream
        );


        // Delete completed TUS temporary upload
        tusFileUploadService.deleteUpload(uploadUri);

    }
}