package com.storage.management.dto.file;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CopyFileRequest {

    @NotNull
    private Long targetVolumeId;

}