
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.service.NotificationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            UserRepository userRepository) {

        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/notifications")
    public String notifications(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        model.addAttribute("notifications",
                notificationService.getUserNotifications(user));

        model.addAttribute("unreadCount",
                notificationService.getUnreadCount(user));

        return "notifications";
    }

    @PostMapping("/notifications/read/{id}")
    public String markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Verify that this notification belongs to the logged-in user
        boolean belongsToUser = notificationService
                .getUserNotifications(user)
                .stream()
                .anyMatch(notification ->
                        notification.getId().equals(id));

        if (belongsToUser) {
            notificationService.markAsRead(id);
        }

        return "redirect:/notifications";
    }
}
