package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String role,
            Model model) {
        System.out.println("REGISTER CONTROLLER CALLED!");

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "register";
        }

        if (!role.equals("STUDENT") && !role.equals("INSTRUCTOR")) {
            model.addAttribute("error", "Please select a valid role!");
            return "register";
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);

        String result = userService.registerUser(user);

        if (!result.equals("Registration successful!")) {
            model.addAttribute("error", result);
            return "register";
        }

        return "redirect:/login?registered";
    }
}