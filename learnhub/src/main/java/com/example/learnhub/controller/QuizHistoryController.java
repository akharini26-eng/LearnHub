
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.service.QuizResultService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class QuizHistoryController {

    private final UserRepository userRepository;
    private final QuizResultService resultService;

    public QuizHistoryController(
            UserRepository userRepository,
            QuizResultService resultService) {

        this.userRepository = userRepository;
        this.resultService = resultService;
    }

    @GetMapping("/quiz-history")
    public String quizHistory(
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        model.addAttribute(
                "results",
                resultService.getStudentResults(student)
        );

        model.addAttribute("studentName", student.getFullName());

        return "quiz-history";
    }
}
