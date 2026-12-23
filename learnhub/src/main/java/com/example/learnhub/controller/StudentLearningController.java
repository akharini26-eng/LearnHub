
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.service.CourseService;
import com.example.learnhub.service.LessonService;
import com.example.learnhub.service.LessonProgressService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.Authentication;

@Controller
public class StudentLearningController {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final LessonService lessonService;
    private final LessonProgressService progressService;
    
    public StudentLearningController(
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository,
            CourseService courseService,
            LessonService lessonService,
            LessonProgressService progressService) {

        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
        this.lessonService = lessonService;
        this.progressService = progressService;
    }


    @GetMapping("/learn/{courseId}")
    public String learnCourse(
            @PathVariable Long courseId,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/courses";
        }

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourseId(student, courseId);

        if (!enrolled) {
            return "redirect:/courses";
        }

        model.addAttribute("course",
                courseService.getCourseById(courseId)
                        .orElseThrow(() -> new RuntimeException("Course not found")));

        model.addAttribute("lessons",
                lessonService.getLessonsByCourse(courseId));

        return "student-learning";
    }


    @GetMapping("/learn/{courseId}/lesson/{lessonId}")
    public String viewLesson(
            @PathVariable Long courseId,
            @PathVariable Long lessonId,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/courses";
        }

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourseId(student, courseId);

        if (!enrolled) {
            return "redirect:/courses";
        }

        var course = courseService.getCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        var lesson = lessonService.getLessonsByCourse(courseId)
                .stream()
                .filter(item -> item.getId().equals(lessonId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        model.addAttribute("course", course);
        model.addAttribute("lesson", lesson);
        boolean completed = progressService.getStudentProgress(student)
                .stream()
                .anyMatch(progress ->
                    progress.getLesson().getId().equals(lessonId)
                    && progress.isCompleted());

        model.addAttribute("completed", completed);

        return "lesson-view";
    }


    @PostMapping("/learn/{courseId}/lesson/{lessonId}/complete")
    public String completeLesson(
            @PathVariable Long courseId,
            @PathVariable Long lessonId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/courses";
        }

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourseId(student, courseId);

        if (!enrolled) {
            return "redirect:/courses";
        }

        boolean lessonBelongsToCourse = lessonService
                .getLessonsByCourse(courseId)
                .stream()
                .anyMatch(lesson -> lesson.getId().equals(lessonId));

        if (!lessonBelongsToCourse) {
            return "redirect:/learn/" + courseId;
        }

        progressService.markCompleted(student, lessonId);

        redirectAttributes.addFlashAttribute(
                "message", "Lesson marked as completed!");

        return "redirect:/learn/" + courseId
                + "/lesson/" + lessonId;
    }


}
