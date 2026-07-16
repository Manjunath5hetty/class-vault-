package com.classvault.controller;

import com.classvault.entity.CoCurricular;
import com.classvault.service.CoCurricularService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/api")
public class CertificateController {

    @Autowired
    private CoCurricularService coCurricularService;

    @GetMapping("/certificates/{id}")
    public ResponseEntity<InputStreamResource> downloadCertificate(@PathVariable Long id) {
        try {
            Optional<CoCurricular> activityOpt = coCurricularService.getActivityById(id);
            if (activityOpt.isPresent() && activityOpt.get().getCertificateFileId() != null) {
                String fileName = activityOpt.get().getCertificateFileId();
                java.nio.file.Path filePath = java.nio.file.Paths.get("uploads/certificates/", fileName);
                if (!java.nio.file.Files.exists(filePath)) {
                    return ResponseEntity.notFound().build();
                }
                java.io.InputStream inputStream = java.nio.file.Files.newInputStream(filePath);
                InputStreamResource resource = new InputStreamResource(inputStream);

                String contentType = java.nio.file.Files.probeContentType(filePath);
                if (contentType == null) contentType = "application/octet-stream";

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            }
        } catch (Exception e) {
            System.err.println("Error downloading certificate: " + e.getMessage());
        }
        return ResponseEntity.notFound().build();
    }
}
