
package com.example.learnhub.controller;

import com.example.learnhub.entity.Quiz;
import com.example.learnhub.service.QuizService;
import com.example.learnhub.service.CourseService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class QuizController {

    private final QuizService quizService;
    private final CourseService courseService;

    public QuizController(QuizService quizService,
                          CourseService courseService) {
        this.quizService = quizService;
        this.courseService = courseService;
    }

    @GetMapping("/instructor/course/{courseId}/quizzes")
    public String manageQuizzes(@PathVariable Long courseId,
                                Model model) {

        model.addAttribute("course",
                courseService.getCourseById(courseId)
                        .orElseThrow(() ->
                                new RuntimeException("Course not found")));

        model.addAttribute("quizzes",
                quizService.getQuizzesByCourse(courseId));

        return "manage-quizzes";
    }

    @GetMapping("/instructor/course/{courseId}/add-quiz")
    public String addQuizPage(@PathVariable Long courseId,
                              Model model) {

        model.addAttribute("course",
                courseService.getCourseById(courseId)
                        .orElseThrow(() ->
                                new RuntimeException("Course not found")));

        model.addAttribute("quiz", new Quiz());

        return "add-quiz";
    }

    @PostMapping("/instructor/course/{courseId}/add-quiz")
    public String saveQuiz(@PathVariable Long courseId,
                           @ModelAttribute Quiz quiz,
                           RedirectAttributes redirectAttributes) {

        quizService.createQuiz(courseId, quiz);

        redirectAttributes.addFlashAttribute(
                "message", "Quiz created successfully!");

        return "redirect:/instructor/course/" + courseId + "/quizzes";
    }

    @PostMapping("/instructor/delete-quiz/{quizId}")
    public String deleteQuiz(@PathVariable Long quizId,
                             @RequestParam Long courseId) {

        quizService.deleteQuiz(quizId);

        return "redirect:/instructor/course/" + courseId + "/quizzes";
    }
}
