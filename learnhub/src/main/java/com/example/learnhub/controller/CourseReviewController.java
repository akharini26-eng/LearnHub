
package com.example.learnhub.controller;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.User;

import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.EnrollmentRepository;

import com.example.learnhub.service.CourseReviewService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CourseReviewController {

    private final CourseReviewService reviewService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseReviewController(
            CourseReviewService reviewService,
            CourseRepository courseRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository) {

        this.reviewService = reviewService;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @PostMapping("/course/{courseId}/review")
    public String submitReview(
            @PathVariable Long courseId,
            @RequestParam int rating,
            @RequestParam String comment,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!"STUDENT".equals(student.getRole())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Only students can submit reviews."
            );
            return "redirect:/courses";
        }

        if (!enrollmentRepository.existsByStudentAndCourseId(student, courseId)) {
            redirectAttributes.addFlashAttribute(
                    "error", "You must enroll in this course before reviewing it."
            );
            return "redirect:/courses";
        }

        try {
            reviewService.addReview(student, course, rating, comment);

            redirectAttributes.addFlashAttribute(
                    "message", "Your review was submitted successfully!"
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/courses";
    }
}
