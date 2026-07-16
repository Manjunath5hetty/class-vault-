package com.classvault.controller;

import com.classvault.entity.*;
import com.classvault.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private FacultyService facultyService;

    @Autowired
    private HODService hodService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private MarksService marksService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private CoCurricularService coCurricularService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Optional<Admin> adminOpt = getCurrentAdmin(authentication);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            long studentCount = studentService.getAllStudents().size();
            long facultyCount = facultyService.getAllFaculty().size();
            long hodCount = hodService.getAllHODs().size();

            model.addAttribute("admin", admin);
            model.addAttribute("studentCount", studentCount);
            model.addAttribute("facultyCount", facultyCount);
            model.addAttribute("hodCount", hodCount);
            return "admin/dashboard";
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/students")
    public String manageStudents(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        return "admin/manage-students";
    }

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("success", "Student deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete student: " + e.getMessage());
        }
        return "redirect:/admin/students";
    }

    @GetMapping("/faculty")
    public String manageFaculty(Model model) {
        List<Faculty> faculty = facultyService.getAllFaculty();
        model.addAttribute("faculty", faculty);
        // compute distinct department count for template (avoid complex Thymeleaf expressions)
        long departmentCount = faculty.stream()
                .map(Faculty::getDepartment)
                .filter(Objects::nonNull)
                .distinct()
                .count();
        model.addAttribute("departmentCount", departmentCount);
        return "admin/manage-faculty";
    }

    @GetMapping("/faculty/toggle/{id}")
    public String toggleFaculty(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Faculty> facultyOpt = facultyService.getFacultyById(id);
            if (facultyOpt.isPresent()) {
                Faculty f = facultyOpt.get();
                if (f.getUser() != null) {
                    f.getUser().setEnabled(!f.getUser().isEnabled());
                    // save user state
                    userService.updateUser(f.getUser());
                    redirectAttributes.addFlashAttribute("success", "Faculty status updated successfully");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update faculty: " + e.getMessage());
        }
        return "redirect:/admin/faculty";
    }

    @GetMapping("/faculty/delete/{id}")
    public String deleteFaculty(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            facultyService.deleteFaculty(id);
            redirectAttributes.addFlashAttribute("success", "Faculty deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete faculty: " + e.getMessage());
        }
        return "redirect:/admin/faculty";
    }

    @GetMapping("/reports")
    public String viewReports(Model model) {
        List<Student> students = studentService.getAllStudents();
        List<Faculty> faculty = facultyService.getAllFaculty();
        List<HOD> hods = hodService.getAllHODs();

        model.addAttribute("students", students);
        model.addAttribute("faculty", faculty);
        model.addAttribute("hods", hods);
    // compute department counts to simplify template logic
    Map<String, Long> studentDeptCounts = students.stream()
        .filter(s -> s.getDepartment() != null)
        .collect(Collectors.groupingBy(Student::getDepartment, Collectors.counting()));

    Map<String, Long> facultyDeptCounts = faculty.stream()
        .filter(f -> f.getDepartment() != null)
        .collect(Collectors.groupingBy(Faculty::getDepartment, Collectors.counting()));

    model.addAttribute("studentDeptCounts", studentDeptCounts);
    model.addAttribute("facultyDeptCounts", facultyDeptCounts);
        return "admin/reports";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/manage-users";
    }

    @GetMapping("/student/view/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        Optional<Student> studentOpt = studentService.getStudentById(id);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            model.addAttribute("student", student);
            model.addAttribute("marks", marksService.getMarksByStudent(student));
            model.addAttribute("attendance", attendanceService.getAttendanceByStudent(student));
            model.addAttribute("activities", coCurricularService.getActivitiesByStudent(student));
            return "admin/student/view";
        }
        return "redirect:/admin/students";
    }

    @GetMapping("/student/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model) {
        Optional<Student> studentOpt = studentService.getStudentById(id);
        if (studentOpt.isPresent()) {
            model.addAttribute("student", studentOpt.get());
            return "admin/student/edit";
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/student/edit/{id}")
    public String updateStudent(@PathVariable Long id, @ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> existingStudent = studentService.getStudentById(id);
            if (existingStudent.isPresent()) {
                Student updatedStudent = existingStudent.get();
                updatedStudent.setName(student.getName());
                updatedStudent.setDepartment(student.getDepartment());
                updatedStudent.setClassName(student.getClassName());
                updatedStudent.setYear(student.getYear());
                updatedStudent.setCourse(student.getCourse());
                updatedStudent.setEmail(student.getEmail());
                updatedStudent.setContact(student.getContact());
                studentService.saveStudent(updatedStudent);
                redirectAttributes.addFlashAttribute("success", "Student updated successfully");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update student: " + e.getMessage());
        }
        return "redirect:/admin/students";
    }

    @GetMapping("/users/toggle/{id}")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userService.findById(id);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setEnabled(!user.isEnabled());
                userService.updateUser(user);
                redirectAttributes.addFlashAttribute("success", "User status updated successfully");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/faculty/view/{id}")
    public String viewFaculty(@PathVariable Long id, Model model) {
        Optional<Faculty> facultyOpt = facultyService.getFacultyById(id);
        if (facultyOpt.isPresent()) {
            Faculty faculty = facultyOpt.get();
            model.addAttribute("faculty", faculty);
            // additional attributes can be added here if needed (e.g., courses taught)
            return "admin/faculty/view";
        }
        return "redirect:/admin/faculty";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    private Optional<Admin> getCurrentAdmin(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        return userOpt.flatMap(adminService::getAdminByUser);
    }
}