
package com.example.learnhub.controller;

import com.example.learnhub.entity.QuizQuestion;
import com.example.learnhub.service.QuizQuestionService;
import com.example.learnhub.service.QuizService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class QuizQuestionController {

    private final QuizQuestionService questionService;
    private final QuizService quizService;

    public QuizQuestionController(
            QuizQuestionService questionService,
            QuizService quizService) {

        this.questionService = questionService;
        this.quizService = quizService;
    }

    @GetMapping("/instructor/quiz/{quizId}/questions")
    public String manageQuestions(
            @PathVariable Long quizId,
            Model model) {

        model.addAttribute("quiz",
                quizService.getQuizById(quizId));

        model.addAttribute("questions",
                questionService.getQuestions(quizId));

        return "manage-questions";
    }

    @GetMapping("/instructor/quiz/{quizId}/add-question")
    public String addQuestionPage(
            @PathVariable Long quizId,
            Model model) {

        model.addAttribute("quiz",
                quizService.getQuizById(quizId));

        model.addAttribute("question", new QuizQuestion());

        return "add-question";
    }

    @PostMapping("/instructor/quiz/{quizId}/add-question")
    public String saveQuestion(
            @PathVariable Long quizId,
            @ModelAttribute QuizQuestion question,
            RedirectAttributes redirectAttributes) {

        questionService.addQuestion(quizId, question);

        redirectAttributes.addFlashAttribute(
                "message", "Question added successfully!");

        return "redirect:/instructor/quiz/" + quizId + "/questions";
    }

    @PostMapping("/instructor/delete-question/{questionId}")
    public String deleteQuestion(
            @PathVariable Long questionId,
            @RequestParam Long quizId) {

        questionService.deleteQuestion(questionId);

        return "redirect:/instructor/quiz/" + quizId + "/questions";
    }
}
