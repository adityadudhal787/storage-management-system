package com.storage.management.dto.dashboard;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DashboardResponse {

    private Long totalVolumes;

    private Long totalFiles;

    private String totalStorage;

    private String usedStorage;

    private String freeStorage;

}