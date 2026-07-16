package com.classvault.controller;

import com.classvault.dto.LoginRequest;
import com.classvault.dto.UserRegistrationDTO;
import com.classvault.entity.*;
import com.classvault.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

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
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequest loginRequest, Model model) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Invalid username or password");
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("userRegistrationDTO", new UserRegistrationDTO());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute UserRegistrationDTO userDTO,
                           BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Validation error: " + result.getAllErrors());
            return "auth/register";
        }

        if (!userDTO.getPassword().equals(userDTO.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match");
            return "auth/register";
        }

        if (userService.usernameExists(userDTO.getUsername())) {
            model.addAttribute("error", "Username already exists");
            return "auth/register";
        }

        try {
            // Create user
            User user = new User();
            user.setUsername(userDTO.getUsername());
            user.setPassword(userDTO.getPassword());
            user.setRole(userDTO.getRole());
            user.setEnabled(true);
            User savedUser = userService.saveUser(user);

            // Create role-specific entity
            switch (userDTO.getRole()) {
                case STUDENT:
                    if (userDTO.getName() == null || userDTO.getClassName() == null || userDTO.getDepartment() == null || userDTO.getEmail() == null || userDTO.getContact() == null) {
                        model.addAttribute("error", "All student fields are required");
                        return "auth/register";
                    }
                    Student student = new Student();
                    student.setUser(savedUser);
                    student.setName(userDTO.getName());
                    student.setClassName(userDTO.getClassName());
                    student.setDepartment(userDTO.getDepartment());
                    student.setEmail(userDTO.getEmail());
                    student.setContact(userDTO.getContact());
                    studentService.saveStudent(student);
                    break;

                case FACULTY:
                    if (userDTO.getName() == null || userDTO.getDepartment() == null || userDTO.getClassName() == null) {
                        model.addAttribute("error", "All faculty fields are required");
                        return "auth/register";
                    }
                    Faculty faculty = new Faculty();
                    faculty.setUser(savedUser);
                    faculty.setName(userDTO.getName());
                    faculty.setDepartment(userDTO.getDepartment());
                    faculty.setClassName(userDTO.getClassName());
                    facultyService.saveFaculty(faculty);
                    break;

                case HOD:
                    if (userDTO.getDepartment() == null) {
                        model.addAttribute("error", "Department is required for HOD");
                        return "auth/register";
                    }
                    HOD hod = new HOD();
                    hod.setUser(savedUser);
                    hod.setDepartment(userDTO.getDepartment());
                    hodService.saveHOD(hod);
                    break;

                case ADMIN:
                    if (userDTO.getName() == null) {
                        model.addAttribute("error", "Name is required for Admin");
                        return "auth/register";
                    }
                    Admin admin = new Admin();
                    admin.setUser(savedUser);
                    admin.setName(userDTO.getName());
                    adminService.saveAdmin(admin);
                    break;
            }

            model.addAttribute("success", "Registration successful! Please login.");
            return "auth/login";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }

    @GetMapping("/logout")
    public String logout() {
        SecurityContextHolder.clearContext();
        return "redirect:/login?logout";
    }
}