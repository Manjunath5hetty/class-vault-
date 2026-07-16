package com.classvault.service;

import com.classvault.entity.CoCurricular;
import com.classvault.entity.Student;
import com.classvault.repository.CoCurricularRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;
import java.util.Optional;

@Service
public class CoCurricularService {

    @Autowired
    private CoCurricularRepository coCurricularRepository;



    public List<CoCurricular> getActivitiesByStudent(Student student) {
        return coCurricularRepository.findByStudentOrderByUploadedAtDesc(student);
    }

    public CoCurricular saveActivity(CoCurricular activity) {
        return coCurricularRepository.save(activity);
    }

    public Optional<CoCurricular> getActivityById(Long id) {
        return coCurricularRepository.findById(id);
    }

    public void deleteActivity(Long id) {
        coCurricularRepository.deleteById(id);
    }

    public String uploadCertificate(Long activityId, MultipartFile certificateFile) throws IOException {
        Optional<CoCurricular> activityOpt = coCurricularRepository.findById(activityId);
        if (activityOpt.isPresent()) {
            CoCurricular activity = activityOpt.get();
            String fileName = "certificate_" + activity.getStudent().getUser().getUsername() +
                    "_" + activity.getActivityName() + "_" + System.currentTimeMillis() +
                    getFileExtension(certificateFile.getOriginalFilename());
            
            // Save file to local storage
            String uploadDir = "uploads/certificates/";
            java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir);
            if (!java.nio.file.Files.exists(uploadPath)) {
                java.nio.file.Files.createDirectories(uploadPath);
            }
            java.nio.file.Path filePath = uploadPath.resolve(fileName);
            java.nio.file.Files.copy(certificateFile.getInputStream(), filePath);
            
            activity.setCertificateFileId(fileName);
            coCurricularRepository.save(activity);
            return fileName;
        }
        throw new RuntimeException("Activity not found with id: " + activityId);
    }

    public String getCertificateUrl(Long activityId) throws IOException {
        Optional<CoCurricular> activityOpt = coCurricularRepository.findById(activityId);
        if (activityOpt.isPresent() && activityOpt.get().getCertificateFileId() != null) {
            return "/uploads/certificates/" + activityOpt.get().getCertificateFileId();
        }
        return null;
    }

    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int lastDotIndex = filename.lastIndexOf(".");
        return (lastDotIndex == -1) ? "" : filename.substring(lastDotIndex);
    }
}