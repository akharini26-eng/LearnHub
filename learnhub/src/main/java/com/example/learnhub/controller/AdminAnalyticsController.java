
package com.example.learnhub.controller;

import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.EnrollmentRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminAnalyticsController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AdminAnalyticsController(
            UserRepository userRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository) {

        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @GetMapping("/admin/analytics")
    public String analytics(Model model) {

        model.addAttribute("totalStudents",
                userRepository.countByRole("STUDENT"));

        model.addAttribute("totalInstructors",
                userRepository.countByRole("INSTRUCTOR"));

        model.addAttribute("totalCourses",
                courseRepository.count());

        model.addAttribute("totalEnrollments",
                enrollmentRepository.count());

        model.addAttribute("activeUsers",
                userRepository.countByActiveTrue());

        model.addAttribute("inactiveUsers",
                userRepository.countByActiveFalse());

        return "admin-analytics";
    }
}
