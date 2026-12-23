
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {

        model.addAttribute("users", userRepository.findAll());

        return "admin-users";
    }

    @PostMapping("/user/toggle/{id}")
    public String toggleUser(@PathVariable Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Prevent Admin from deactivating their own account
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin/users?error=admin";
        }

        user.setActive(!user.isActive());

        userRepository.save(user);

        return "redirect:/admin/users";
    }
}
