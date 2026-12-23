
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Enrollment;
import com.example.learnhub.entity.LessonProgress;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.service.LessonService;
import com.example.learnhub.service.LessonProgressService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ProgressController {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonService lessonService;
    private final LessonProgressService progressService;

    public ProgressController(
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository,
            LessonService lessonService,
            LessonProgressService progressService) {

        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonService = lessonService;
        this.progressService = progressService;
    }

    @GetMapping("/progress")
    public String progress(Authentication authentication, Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent(student);

        List<LessonProgress> completedProgress =
                progressService.getStudentProgress(student);

        List<Map<String, Object>> courseProgress = new ArrayList<>();

        int totalLessons = 0;
        int completedLessons = 0;

        for (Enrollment enrollment : enrollments) {

            var course = enrollment.getCourse();

            int courseTotal = lessonService
                    .getLessonsByCourse(course.getId()).size();

            int courseCompleted = (int) completedProgress.stream()
                    .filter(p -> p.isCompleted()
                            && p.getLesson().getCourse().getId()
                                    .equals(course.getId()))
                    .count();

            int percentage = courseTotal == 0
                    ? 0
                    : (courseCompleted * 100) / courseTotal;

            Map<String, Object> item = new HashMap<>();
            item.put("course", course);
            item.put("totalLessons", courseTotal);
            item.put("completedLessons", courseCompleted);
            item.put("percentage", percentage);

            courseProgress.add(item);

            totalLessons += courseTotal;
            completedLessons += courseCompleted;
        }

        int overallPercentage = totalLessons == 0
                ? 0
                : (completedLessons * 100) / totalLessons;

        model.addAttribute("courseProgress", courseProgress);
        model.addAttribute("totalCourses", enrollments.size());
        model.addAttribute("totalLessons", totalLessons);
        model.addAttribute("completedLessons", completedLessons);
        model.addAttribute("overallPercentage", overallPercentage);

        return "progress";
    }
}
