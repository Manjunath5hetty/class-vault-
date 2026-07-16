package com.classvault.controller;

import com.classvault.entity.HOD;
import com.classvault.entity.Student;
import com.classvault.service.HODService;
import com.classvault.service.StudentService;
import com.classvault.service.UserService;
import com.classvault.service.MarksService;
import com.classvault.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/hod")
public class HODController {

    @Autowired
    private HODService hodService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private UserService userService;

    @Autowired
    private MarksService marksService;

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        try {
            Optional<HOD> hodOpt = getCurrentHOD(authentication);
            if (hodOpt.isPresent()) {
                HOD hod = hodOpt.get();
                if (hod.getDepartment() == null) {
                    return "redirect:/access-denied";
                }
                List<Student> students = studentService.getStudentsByDepartment(hod.getDepartment());

                model.addAttribute("hod", hod);
                model.addAttribute("studentCount", students == null ? 0 : students.size());
                model.addAttribute("department", hod.getDepartment());
                return "hod/dashboard";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/students")
    public String viewDepartmentStudents(Authentication authentication, Model model,
                                         @RequestParam(required = false) String search) {
        try {
            Optional<HOD> hodOpt = getCurrentHOD(authentication);
            if (hodOpt.isPresent()) {
                HOD hod = hodOpt.get();
                if (hod.getDepartment() == null) {
                    return "redirect:/access-denied";
                }
                List<Student> students;

                if (search != null && !search.trim().isEmpty()) {
                    students = studentService.searchStudentsByDepartment(hod.getDepartment(), search);
                } else {
                    students = studentService.getStudentsByDepartment(hod.getDepartment());
                }

                model.addAttribute("hod", hod);
                model.addAttribute("students", students == null ? java.util.List.of() : students);
                model.addAttribute("search", search);
                return "hod/department-students";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/reports")
    public String viewReports(Authentication authentication, Model model) {
        try {
            Optional<HOD> hodOpt = getCurrentHOD(authentication);
            if (hodOpt.isPresent()) {
                HOD hod = hodOpt.get();
                if (hod.getDepartment() == null) {
                    return "redirect:/access-denied";
                }
                List<Student> students = studentService.getStudentsByDepartment(hod.getDepartment());

                // Calculate department statistics
                long totalStudents = students == null ? 0 : students.size();
                long studentsWithResume = students == null ? 0 : students.stream()
                        .filter(s -> {
                            try { return s.getResumeFileId() != null; } catch (Exception ex) { return false; }
                        })
                        .count();

                model.addAttribute("hod", hod);
                model.addAttribute("students", students == null ? java.util.List.of() : students);
                model.addAttribute("department", hod.getDepartment());
                model.addAttribute("totalStudents", totalStudents);
                model.addAttribute("studentsWithResume", studentsWithResume);
                return "hod/reports";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/student/{id}")
    public String viewStudentDetails(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            Optional<HOD> hodOpt = getCurrentHOD(authentication);
            Optional<Student> studentOpt = studentService.getStudentById(id);

            if (hodOpt.isPresent() && studentOpt.isPresent()) {
                HOD hod = hodOpt.get();
                Student student = studentOpt.get();

                // Check if student belongs to HOD's department
                if (student.getDepartment() == null || !student.getDepartment().equals(hod.getDepartment())) {
                    return "redirect:/access-denied";
                }

                model.addAttribute("hod", hod);
                model.addAttribute("student", student);
                model.addAttribute("marks", marksService.getMarksByStudent(student));
                model.addAttribute("attendance", attendanceService.getAttendanceByStudent(student));
                return "hod/student-details";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/hod/students";
    }

    @GetMapping("/api/student/{id}/marks")
    @ResponseBody
    public ResponseEntity<?> getStudentMarks(@PathVariable Long id, Authentication authentication) {
        try {
            Optional<HOD> hodOpt = getCurrentHOD(authentication);
            Optional<Student> studentOpt = studentService.getStudentById(id);
            
            if (hodOpt.isPresent() && studentOpt.isPresent()) {
                HOD hod = hodOpt.get();
                Student student = studentOpt.get();

                // Check if student belongs to HOD's department
                if (student.getDepartment() == null || !student.getDepartment().equals(hod.getDepartment())) {
                    return ResponseEntity.status(403).body("Access denied");
                }

                return ResponseEntity.ok(marksService.getMarksByStudent(student));
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error fetching marks");
        }
    }

    @GetMapping("/api/student/{id}/attendance")
    @ResponseBody
    public ResponseEntity<?> getStudentAttendance(@PathVariable Long id, Authentication authentication) {
        try {
            Optional<HOD> hodOpt = getCurrentHOD(authentication);
            Optional<Student> studentOpt = studentService.getStudentById(id);
            
            if (hodOpt.isPresent() && studentOpt.isPresent()) {
                HOD hod = hodOpt.get();
                Student student = studentOpt.get();

                // Check if student belongs to HOD's department
                if (student.getDepartment() == null || !student.getDepartment().equals(hod.getDepartment())) {
                    return ResponseEntity.status(403).body("Access denied");
                }

                return ResponseEntity.ok(attendanceService.getAttendanceByStudent(student));
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error fetching attendance");
        }
    }

    private Optional<HOD> getCurrentHOD(Authentication authentication) {
        String username = authentication.getName();
        Optional<com.classvault.entity.User> userOpt = userService.findByUsername(username);
        return userOpt.flatMap(hodService::getHODByUser);
    }
}