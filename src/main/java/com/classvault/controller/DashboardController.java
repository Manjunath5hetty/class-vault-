package com.classvault.controller;

import com.classvault.entity.User;
import com.classvault.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            model.addAttribute("username", username);
            model.addAttribute("role", user.getRole());

            switch (user.getRole()) {
                case STUDENT:
                    return "redirect:/student/dashboard";
                case FACULTY:
                    return "redirect:/faculty/dashboard";
                case HOD:
                    return "redirect:/hod/dashboard";
                case ADMIN:
                    return "redirect:/admin/dashboard";
                default:
                    return "redirect:/access-denied";
            }
        }

        return "redirect:/login";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}