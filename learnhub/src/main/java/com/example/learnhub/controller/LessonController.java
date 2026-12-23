
package com.example.learnhub.controller;

import com.example.learnhub.entity.Lesson;
import com.example.learnhub.service.LessonService;
import com.example.learnhub.service.CourseService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LessonController {

    private final LessonService lessonService;
    private final CourseService courseService;

    public LessonController(
            LessonService lessonService,
            CourseService courseService) {

        this.lessonService = lessonService;
        this.courseService = courseService;
    }

    @GetMapping("/instructor/course/{courseId}/lessons")
    public String manageLessons(
            @PathVariable Long courseId,
            Model model) {

        model.addAttribute("course",
                courseService.getCourseById(courseId)
                        .orElseThrow(() -> new RuntimeException("Course not found")));

        model.addAttribute("lessons",
                lessonService.getLessonsByCourse(courseId));

        return "manage-lessons";
    }

    @GetMapping("/instructor/course/{courseId}/add-lesson")
    public String addLessonPage(
            @PathVariable Long courseId,
            Model model) {

        model.addAttribute("course",
                courseService.getCourseById(courseId)
                        .orElseThrow(() -> new RuntimeException("Course not found")));

        model.addAttribute("lesson", new Lesson());

        return "add-lesson";
    }

    @PostMapping("/instructor/course/{courseId}/add-lesson")
    public String saveLesson(
            @PathVariable Long courseId,
            @ModelAttribute Lesson lesson) {

        lessonService.addLesson(courseId, lesson);

        return "redirect:/instructor/course/" + courseId + "/lessons";
    }

    @PostMapping("/instructor/delete-lesson/{lessonId}")
    public String deleteLesson(
            @PathVariable Long lessonId,
            @RequestParam Long courseId) {

        lessonService.deleteLesson(lessonId);

        return "redirect:/instructor/course/" + courseId + "/lessons";
    }
}
