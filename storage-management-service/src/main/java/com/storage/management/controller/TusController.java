package com.storage.management.controller;

import com.storage.management.service.tus.TusUploadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.desair.tus.server.TusFileUploadService;
import me.desair.tus.server.upload.UploadInfo;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import me.desair.tus.server.upload.UploadInfo;
@RestController
@RequiredArgsConstructor
public class TusController {

    private final TusFileUploadService tusFileUploadService;
    private final TusUploadService tusUploadService;

    @RequestMapping(value = {"/api/v1/tus", "/api/v1/tus/**"})
    public void tus(HttpServletRequest request,
                    HttpServletResponse response) throws Exception {

        System.out.println("===== TUS REQUEST =====");
        System.out.println("Method : " + request.getMethod());
        System.out.println("URI    : " + request.getRequestURI());

        // Let the TUS server process the request first
        tusFileUploadService.process(request, response);

        // Only after PATCH requests
        if ("PATCH".equalsIgnoreCase(request.getMethod())) {

            String uploadUri = request.getRequestURI();

            try {

                UploadInfo uploadInfo =
                        tusFileUploadService.getUploadInfo(uploadUri);

                System.out.println("===== UPLOAD INFO =====");
                System.out.println("Offset      = " + uploadInfo.getOffset());
                System.out.println("Length      = " + uploadInfo.getLength());
                System.out.println("In Progress = " + uploadInfo.isUploadInProgress());
                if (uploadInfo != null) {

                    System.out.println(
                            "Offset = " + uploadInfo.getOffset()
                    );

                    System.out.println(
                            "Length = " + uploadInfo.getLength()
                    );

                    // Execute ONLY when upload is completely finished
                    if (!uploadInfo.isUploadInProgress()) {

                        System.out.println("UPLOAD COMPLETED");

                        tusUploadService.processCompletedUpload(uploadUri);

                    }

                }

            } catch (Exception e) {

                e.printStackTrace();

            }

        }

    }

}