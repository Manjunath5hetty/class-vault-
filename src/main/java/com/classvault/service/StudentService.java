package com.classvault.service;

import com.classvault.entity.Student;
import com.classvault.entity.User;
import com.classvault.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;


    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Optional<Student> getStudentByUser(User user) {
        return studentRepository.findByUser(user);
    }

    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }

    public List<Student> getStudentsByClassName(String className) {
        return studentRepository.findByClassName(className);
    }

    public List<Student> searchStudents(String name) {
        return studentRepository.findByNameContaining(name);
    }

    public List<Student> searchStudentsByDepartment(String department, String name) {
        return studentRepository.findByDepartmentAndNameContaining(department, name);
    }

    public String uploadResume(Long studentId, MultipartFile resumeFile) throws IOException {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            String fileName = "resume_" + student.getUser().getUsername() + "_" + System.currentTimeMillis() + ".pdf";
            // Save file to local storage
            String uploadDir = "uploads/resumes/";
            java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir);
            if (!java.nio.file.Files.exists(uploadPath)) {
                java.nio.file.Files.createDirectories(uploadPath);
            }
            java.nio.file.Path filePath = uploadPath.resolve(fileName);
            java.nio.file.Files.copy(resumeFile.getInputStream(), filePath);
            
            student.setResumeFileId(fileName);
            studentRepository.save(student);
            return fileName;
        }
        throw new RuntimeException("Student not found with id: " + studentId);
    }

    public String uploadPhoto(Long studentId, MultipartFile photoFile) throws IOException {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            String ext = "";
            String original = photoFile.getOriginalFilename();
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf('.'));
            }
            String fileName = "photo_" + student.getUser().getUsername() + "_" + System.currentTimeMillis() + ext;
            String uploadDir = "uploads/photos/";
            java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir);
            if (!java.nio.file.Files.exists(uploadPath)) {
                java.nio.file.Files.createDirectories(uploadPath);
            }
            java.nio.file.Path filePath = uploadPath.resolve(fileName);
            java.nio.file.Files.copy(photoFile.getInputStream(), filePath);

            student.setPhotoFileId(fileName);
            studentRepository.save(student);
            return fileName;
        }
        throw new RuntimeException("Student not found with id: " + studentId);
    }

    public String getResumeUrl(Long studentId) throws IOException {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isPresent() && studentOpt.get().getResumeFileId() != null) {
            return "/uploads/resumes/" + studentOpt.get().getResumeFileId();
        }
        return null;
    }
}