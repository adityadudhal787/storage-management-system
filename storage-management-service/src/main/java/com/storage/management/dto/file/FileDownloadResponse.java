package com.storage.management.dto.file;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileDownloadResponse {

    private byte[] file;

    private String fileName;

    private String contentType;
}