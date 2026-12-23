
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.QuizResultRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class InstructorReportController {

    private final UserRepository userRepository;
    private final QuizResultRepository quizResultRepository;

    public InstructorReportController(
            UserRepository userRepository,
            QuizResultRepository quizResultRepository) {

        this.userRepository = userRepository;
        this.quizResultRepository = quizResultRepository;
    }

    @GetMapping("/instructor/reports")
    public String instructorReports(
            Authentication authentication,
            Model model) {

        User instructor = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("Instructor not found"));

        model.addAttribute("fullName", instructor.getFullName());

        model.addAttribute("results",
                quizResultRepository
                    .findByQuiz_Course_InstructorOrderBySubmittedAtDesc(
                        instructor.getEmail()
                    ));

        return "instructor-reports";
    }
}
