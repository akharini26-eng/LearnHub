package com.example.learnhub.controller;

import com.example.learnhub.entity.Course;
import com.example.learnhub.repository.CourseRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminCourseController {

    private final CourseRepository courseRepository;

    public AdminCourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping("/admin/courses")
    public String manageCourses(Model model) {

        model.addAttribute("courses", courseRepository.findAll());

        return "admin-courses";
    }

    @PostMapping("/admin/course/toggle/{id}")
    public String toggleCourse(@PathVariable Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        course.setPublished(!course.isPublished());

        courseRepository.save(course);

        return "redirect:/admin/courses";
    }
}