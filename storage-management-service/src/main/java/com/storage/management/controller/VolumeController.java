package com.storage.management.controller;

import com.storage.management.dto.volume.CreateVolumeRequest;
import com.storage.management.dto.volume.VolumeResponse;
import com.storage.management.service.VolumeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/volumes")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class VolumeController {

    private final VolumeService volumeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VolumeResponse createVolume(@Valid @RequestBody CreateVolumeRequest request) {
        return volumeService.createVolume(request);
    }
    @PutMapping("/{id}")
    public VolumeResponse updateVolume(
            @PathVariable Long id,
            @Valid @RequestBody CreateVolumeRequest request) {

        return volumeService.updateVolume(id, request);
    }

    @GetMapping
    public List<VolumeResponse> getAllVolumes() {
        return volumeService.getAllVolumes();
    }

    @GetMapping("/{id}")
    public VolumeResponse getVolumeById(@PathVariable Long id) {
        return volumeService.getVolumeById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVolume(@PathVariable Long id) {
        volumeService.deleteVolume(id);
    }
}