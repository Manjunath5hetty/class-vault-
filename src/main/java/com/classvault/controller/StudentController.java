package com.classvault.controller;

import com.classvault.entity.Student;
import com.classvault.entity.User;
import com.classvault.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private MarksService marksService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private CoCurricularService coCurricularService;

    @Autowired
    private UserService userService;



    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);

        if (userOpt.isPresent()) {
            Optional<Student> studentOpt = studentService.getStudentByUser(userOpt.get());
            if (studentOpt.isPresent()) {
                Student student = studentOpt.get();
                model.addAttribute("student", student);
                model.addAttribute("marks", marksService.getMarksByStudent(student));
                model.addAttribute("attendance", attendanceService.getAttendanceByStudent(student));
                model.addAttribute("activities", coCurricularService.getActivitiesByStudent(student));
                return "student/dashboard";
            }
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        Optional<Student> studentOpt = getCurrentStudent(authentication);
        if (studentOpt.isPresent()) {
            model.addAttribute("student", studentOpt.get());
            // Add profile completion percentage
            model.addAttribute("profileCompletion", calculateProfileCompletion(studentOpt.get()));
            return "student/profile";
        }
        return "redirect:/access-denied";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute Student student,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        Optional<Student> existingStudentOpt = getCurrentStudent(authentication);
        if (existingStudentOpt.isPresent()) {
            Student existingStudent = existingStudentOpt.get();
            existingStudent.setName(student.getName());
            existingStudent.setDob(student.getDob());
            existingStudent.setEmail(student.getEmail());
            existingStudent.setContact(student.getContact());
            existingStudent.setYear(student.getYear());
            existingStudent.setCourse(student.getCourse());

            studentService.saveStudent(existingStudent);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Student not found");
        }
        return "redirect:/student/profile";
    }

    @PostMapping("/resume/upload")
    public String uploadResume(@RequestParam("resume") MultipartFile resumeFile,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> studentOpt = getCurrentStudent(authentication);
            if (studentOpt.isPresent() && !resumeFile.isEmpty()) {
                // Check file type
                String contentType = resumeFile.getContentType();
                if (!"application/pdf".equals(contentType) &&
                        !"application/msword".equals(contentType) &&
                        !"application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(contentType)) {
                    redirectAttributes.addFlashAttribute("error", "Only PDF and Word documents are allowed");
                    return "redirect:/student/profile";
                }

                // Check file size (10MB)
                if (resumeFile.getSize() > 10 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("error", "File size must be less than 10MB");
                    return "redirect:/student/profile";
                }

                studentService.uploadResume(studentOpt.get().getId(), resumeFile);
                redirectAttributes.addFlashAttribute("success", "Resume uploaded successfully");
            } else {
                redirectAttributes.addFlashAttribute("error", "Please select a file to upload");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload resume: " + e.getMessage());
        }
        return "redirect:/student/profile";
    }

    @GetMapping("/resume/view")
    public String viewResume(Authentication authentication, Model model) {
        try {
            Optional<Student> studentOpt = getCurrentStudent(authentication);
            if (studentOpt.isPresent() && studentOpt.get().getResumeFileId() != null) {
                // Provide a streaming endpoint URL so the resume can be embedded or viewed inline
                model.addAttribute("resumeStreamUrl", "/student/resume/stream");
                model.addAttribute("student", studentOpt.get());
                return "student/resume-view";
            } else {
                return "redirect:/student/profile?error=No resume uploaded";
            }
        } catch (Exception e) {
            return "redirect:/student/profile?error=Failed to load resume: " + e.getMessage();
        }
    }

    @GetMapping("/resume/stream")
    public ResponseEntity<InputStreamResource> streamResume(Authentication authentication) {
        try {
            Optional<Student> studentOpt = getCurrentStudent(authentication);
            if (studentOpt.isPresent() && studentOpt.get().getResumeFileId() != null) {
                Student student = studentOpt.get();
                String fileName = student.getResumeFileId();
                java.nio.file.Path filePath = java.nio.file.Paths.get("uploads/resumes/", fileName);

                if (!java.nio.file.Files.exists(filePath)) {
                    return ResponseEntity.notFound().build();
                }

                java.io.InputStream inputStream = java.nio.file.Files.newInputStream(filePath);
                InputStreamResource resource = new InputStreamResource(inputStream);

                String contentType = java.nio.file.Files.probeContentType(filePath);
                if (contentType == null) contentType = "application/octet-stream";

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            }
        } catch (Exception e) {
            System.err.println("Error streaming resume: " + e.getMessage());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/photo/upload")
    public String uploadPhoto(@RequestParam("photo") MultipartFile photoFile,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> studentOpt = getCurrentStudent(authentication);
            if (studentOpt.isPresent() && !photoFile.isEmpty()) {
                String contentType = photoFile.getContentType();
                if (contentType == null || !(contentType.startsWith("image/"))) {
                    redirectAttributes.addFlashAttribute("error", "Only image files are allowed for profile photo");
                    return "redirect:/student/profile";
                }

                if (photoFile.getSize() > 5 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("error", "Photo size must be less than 5MB");
                    return "redirect:/student/profile";
                }

                studentService.uploadPhoto(studentOpt.get().getId(), photoFile);
                redirectAttributes.addFlashAttribute("success", "Profile photo updated successfully");
            } else {
                redirectAttributes.addFlashAttribute("error", "Please select a photo to upload");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload photo: " + e.getMessage());
        }
        return "redirect:/student/profile";
    }

    @GetMapping("/resume/download")
    public ResponseEntity<InputStreamResource> downloadResume(Authentication authentication) {
        try {
            Optional<Student> studentOpt = getCurrentStudent(authentication);
            if (studentOpt.isPresent() && studentOpt.get().getResumeFileId() != null) {
                Student student = studentOpt.get();
                String fileName = student.getResumeFileId();
                java.nio.file.Path filePath = java.nio.file.Paths.get("uploads/resumes/", fileName);
                
                if (!java.nio.file.Files.exists(filePath)) {
                    return ResponseEntity.notFound().build();
                }
                
                java.io.InputStream inputStream = java.nio.file.Files.newInputStream(filePath);
                InputStreamResource resource = new InputStreamResource(inputStream);

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                        .contentType(MediaType.APPLICATION_PDF)
                        .body(resource);
            }
        } catch (Exception e) {
            // Log the error
            System.err.println("Error downloading resume: " + e.getMessage());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/marks")
    public String viewMarks(Authentication authentication, Model model) {
        Optional<Student> studentOpt = getCurrentStudent(authentication);
        if (studentOpt.isPresent()) {
            model.addAttribute("student", studentOpt.get());
            model.addAttribute("marks", marksService.getMarksByStudent(studentOpt.get()));
            return "student/marks";
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/attendance")
    public String viewAttendance(Authentication authentication, Model model) {
        Optional<Student> studentOpt = getCurrentStudent(authentication);
        if (studentOpt.isPresent()) {
            model.addAttribute("student", studentOpt.get());
            model.addAttribute("attendance", attendanceService.getAttendanceByStudent(studentOpt.get()));
            return "student/attendance";
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/activities")
    public String viewActivities(Authentication authentication, Model model) {
        Optional<Student> studentOpt = getCurrentStudent(authentication);
        if (studentOpt.isPresent()) {
            model.addAttribute("student", studentOpt.get());
            model.addAttribute("activities", coCurricularService.getActivitiesByStudent(studentOpt.get()));
            return "student/activities";
        }
        return "redirect:/access-denied";
    }

    private Optional<Student> getCurrentStudent(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        return userOpt.flatMap(studentService::getStudentByUser);
    }

    private int calculateProfileCompletion(Student student) {
        int completion = 0;

        // Check personal information (25%)
        if (student.getName() != null && !student.getName().trim().isEmpty()) {
            completion += 25;
        }

        // Check contact details (25%)
        if (student.getEmail() != null && !student.getEmail().trim().isEmpty() &&
                student.getContact() != null && !student.getContact().trim().isEmpty()) {
            completion += 25;
        }

        // Check academic information (25%)
        if (student.getYear() != null && !student.getYear().trim().isEmpty() &&
                student.getCourse() != null && !student.getCourse().trim().isEmpty()) {
            completion += 25;
        }

        // Check resume (25%)
        if (student.getResumeFileId() != null && !student.getResumeFileId().trim().isEmpty()) {
            completion += 25;
        }

        return completion;
    }

    // Model attribute for profile completion (available to all student pages)
    @ModelAttribute
    public void addProfileCompletion(Model model, Authentication authentication) {
        Optional<Student> studentOpt = getCurrentStudent(authentication);
        if (studentOpt.isPresent()) {
            model.addAttribute("profileCompletion", calculateProfileCompletion(studentOpt.get()));
        }
    }
}