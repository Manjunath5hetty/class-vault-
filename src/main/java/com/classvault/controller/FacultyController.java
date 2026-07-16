package com.classvault.controller;

import com.classvault.entity.*;
import com.classvault.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    @Autowired
    private FacultyService facultyService;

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
        Optional<Faculty> facultyOpt = getCurrentFaculty(authentication);
        if (facultyOpt.isPresent()) {
            Faculty faculty = facultyOpt.get();
            List<Student> students = studentService.getStudentsByClassName(faculty.getClassName());

            model.addAttribute("faculty", faculty);
            model.addAttribute("studentCount", students.size());
            return "faculty/dashboard";
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/students")
    public String viewStudents(Authentication authentication, Model model) {
        Optional<Faculty> facultyOpt = getCurrentFaculty(authentication);
        if (facultyOpt.isPresent()) {
            Faculty faculty = facultyOpt.get();
            List<Student> students = studentService.getStudentsByClassName(faculty.getClassName());

            model.addAttribute("faculty", faculty);
            model.addAttribute("students", students);
            return "faculty/student-list";
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/marks/manage")
    public String manageMarks(Authentication authentication, Model model) {
        Optional<Faculty> facultyOpt = getCurrentFaculty(authentication);
        if (facultyOpt.isPresent()) {
            Faculty faculty = facultyOpt.get();
            List<Student> students = studentService.getStudentsByClassName(faculty.getClassName());

            model.addAttribute("faculty", faculty);
            model.addAttribute("students", students);
            return "faculty/manage-marks";
        }
        return "redirect:/access-denied";
    }

    @PostMapping("/marks/save")
    public String saveMarks(@RequestParam Long studentId,
                            @RequestParam String subject,
                            @RequestParam String semester,
                            @RequestParam Integer marks,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> studentOpt = studentService.getStudentById(studentId);
            if (studentOpt.isPresent()) {
                Marks mark = new Marks(studentOpt.get(), subject, semester, marks);
                marksService.saveMarks(mark);
                redirectAttributes.addFlashAttribute("success", "Marks saved successfully");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save marks: " + e.getMessage());
        }
        return "redirect:/faculty/marks/manage";
    }

    @GetMapping("/attendance/manage")
    public String manageAttendance(Authentication authentication, Model model) {
        Optional<Faculty> facultyOpt = getCurrentFaculty(authentication);
        if (facultyOpt.isPresent()) {
            Faculty faculty = facultyOpt.get();
            List<Student> students = studentService.getStudentsByClassName(faculty.getClassName());

            model.addAttribute("faculty", faculty);
            model.addAttribute("students", students);
            return "faculty/manage-attendance";
        }
        return "redirect:/access-denied";
    }

    @PostMapping("/attendance/save")
    public String saveAttendance(@RequestParam Long studentId,
                                 @RequestParam String subject,
                                 @RequestParam String semester,
                                 @RequestParam Double percentage,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> studentOpt = studentService.getStudentById(studentId);
            if (studentOpt.isPresent()) {
                Attendance attendance = new Attendance(studentOpt.get(), subject, semester, percentage);
                attendanceService.saveAttendance(attendance);
                redirectAttributes.addFlashAttribute("success", "Attendance saved successfully");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save attendance: " + e.getMessage());
        }
        return "redirect:/faculty/attendance/manage";
    }

    @PostMapping("/activities/add")
    public String addActivity(@RequestParam Long studentId,
                              @RequestParam String activityName,
                              @RequestParam String description,
                              @RequestParam(value = "certificate", required = false) MultipartFile certificateFile,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> studentOpt = studentService.getStudentById(studentId);
            if (studentOpt.isPresent()) {
                CoCurricular activity = new CoCurricular();
                activity.setStudent(studentOpt.get());
                activity.setActivityName(activityName);
                activity.setDescription(description);
                activity.setUploadedBy(authentication.getName());

                CoCurricular savedActivity = coCurricularService.saveActivity(activity);

                if (certificateFile != null && !certificateFile.isEmpty()) {
                    coCurricularService.uploadCertificate(savedActivity.getId(), certificateFile);
                }

                redirectAttributes.addFlashAttribute("success", "Activity added successfully");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add activity: " + e.getMessage());
        }
        return "redirect:/faculty/students";
    }

    private Optional<Faculty> getCurrentFaculty(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        return userOpt.flatMap(facultyService::getFacultyByUser);
    }
}