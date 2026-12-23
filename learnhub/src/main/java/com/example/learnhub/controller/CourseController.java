
package com.example.learnhub.controller;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.CourseReview;
import com.example.learnhub.entity.User;
import com.example.learnhub.service.CourseService;
import com.example.learnhub.service.CourseReviewService;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.CourseRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

@Controller
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseReviewService reviewService;

    public CourseController(
            CourseService courseService,
            UserRepository userRepository,
            CourseRepository courseRepository,
            CourseReviewService reviewService) {

        this.courseService = courseService;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.reviewService = reviewService;
    }

    @GetMapping("/courses")
    public String courses(Authentication authentication, Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Course> courses;

        if ("INSTRUCTOR".equalsIgnoreCase(user.getRole())
                || "ADMIN".equalsIgnoreCase(user.getRole())) {

            courses = courseService.getAllCourses();

        } else {

            courses = courseRepository.findByPublishedTrue();
        }

        Map<Long, Double> averageRatings = new HashMap<>();
        Map<Long, Long> reviewCounts = new HashMap<>();
        Map<Long, List<CourseReview>> reviewsByCourse = new HashMap<>();

        for (Course course : courses) {

            averageRatings.put(
                    course.getId(),
                    reviewService.getAverageRating(course)
            );

            reviewCounts.put(
                    course.getId(),
                    reviewService.getReviewCount(course)
            );

            reviewsByCourse.put(
                    course.getId(),
                    reviewService.getCourseReviews(course)
            );
        }

        model.addAttribute("courses", courses);
        model.addAttribute("role", user.getRole());
        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("reviewCounts", reviewCounts);
        model.addAttribute("reviewsByCourse", reviewsByCourse);

        return "courses";
    }

    @GetMapping("/add-course")
    public String addCoursePage() {
        return "add-course";
    }

    @PostMapping("/add-course")
    public String saveCourse(
            @ModelAttribute Course course,
            Authentication authentication) {

        course.setInstructor(authentication.getName());
        course.setPublished(true);

        courseService.addCourse(course);

        return "redirect:/courses";
    }
}
