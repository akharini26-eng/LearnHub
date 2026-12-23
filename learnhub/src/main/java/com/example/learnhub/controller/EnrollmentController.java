
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.service.EnrollmentService;
import com.example.learnhub.service.NotificationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public EnrollmentController(
            EnrollmentService enrollmentService,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.enrollmentService = enrollmentService;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @PostMapping("/enroll/{courseId}")
    public String enroll(
            @PathVariable Long courseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/courses";
        }

        String result = enrollmentService.enrollStudent(student, courseId);

        // Send notification only after a successful new enrollment
        if (result != null && result.toLowerCase().contains("success")) {
            notificationService.sendNotification(
                    student,
                    "You have successfully enrolled in a new course!"
            );
        }

        redirectAttributes.addFlashAttribute("message", result);

        return "redirect:/courses";
    }

    @GetMapping("/my-courses")
    public String myCourses(Authentication authentication, Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute(
                "enrollments",
                enrollmentService.getStudentEnrollments(student)
        );

        return "my-courses";
    }
}
