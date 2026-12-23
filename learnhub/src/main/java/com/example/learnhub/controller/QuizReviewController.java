
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.entity.QuizResult;

import com.example.learnhub.repository.UserRepository;

import com.example.learnhub.service.QuizResultService;
import com.example.learnhub.service.QuizAnswerService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.Authentication;

@Controller
public class QuizReviewController {

    private final UserRepository userRepository;
    private final QuizResultService resultService;
    private final QuizAnswerService answerService;

    public QuizReviewController(
            UserRepository userRepository,
            QuizResultService resultService,
            QuizAnswerService answerService) {

        this.userRepository = userRepository;
        this.resultService = resultService;
        this.answerService = answerService;
    }

    @GetMapping("/student/quiz/review/{resultId}")
    public String reviewQuiz(
            @PathVariable Long resultId,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        QuizResult result = resultService.getResultById(resultId);

        // Students can only review their own attempts
        if (!result.getStudent().getId().equals(student.getId())) {
            return "redirect:/quiz-history";
        }

        model.addAttribute("result", result);
        model.addAttribute("quiz", result.getQuiz());

        model.addAttribute(
                "answers",
                answerService.getAnswersByResult(result)
        );

        return "quiz-review";
    }
}
