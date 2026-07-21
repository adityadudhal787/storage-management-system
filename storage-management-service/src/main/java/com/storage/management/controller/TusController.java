package com.storage.management.controller;

import com.storage.management.service.tus.TusUploadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import me.desair.tus.server.TusFileUploadService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        tusFileUploadService.process(request, response);

        if ("PATCH".equalsIgnoreCase(request.getMethod())) {

            System.out.println("PATCH COMPLETED");

            String uploadUri = request.getRequestURI();

            try {
                tusUploadService.processCompletedUpload(uploadUri);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}