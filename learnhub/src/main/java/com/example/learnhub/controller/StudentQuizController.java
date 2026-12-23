
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.QuizQuestion;
import com.example.learnhub.entity.QuizResult;
import com.example.learnhub.entity.QuizAnswer;

import com.example.learnhub.service.QuizAnswerService;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.service.QuizService;
import com.example.learnhub.service.QuizQuestionService;
import com.example.learnhub.service.QuizResultService;
import com.example.learnhub.service.NotificationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

@Controller
public class StudentQuizController {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizService quizService;
    private final QuizQuestionService questionService;
    private final QuizResultService resultService;
    private final QuizAnswerService answerService;
    private final NotificationService notificationService;

    public StudentQuizController(
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository,
            QuizService quizService,
            QuizQuestionService questionService,
            QuizResultService resultService,
            QuizAnswerService answerService,
            NotificationService notificationService) {

        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.quizService = quizService;
        this.questionService = questionService;
        this.resultService = resultService;
        this.answerService = answerService;
        this.notificationService = notificationService;
    }

    @GetMapping("/student/course/{courseId}/quizzes")
    public String studentQuizzes(
            @PathVariable Long courseId,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourseId(student, courseId);

        if (!enrolled) {
            return "redirect:/courses";
        }

        model.addAttribute("quizzes",
                quizService.getQuizzesByCourse(courseId));

        model.addAttribute("courseId", courseId);

        return "student-quizzes";
    }

    @GetMapping("/student/quiz/{quizId}/start")
    public String startQuiz(
            @PathVariable Long quizId,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        Quiz quiz = quizService.getQuizById(quizId);

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourseId(
                        student, quiz.getCourse().getId());

        if (!enrolled) {
            return "redirect:/courses";
        }

        List<QuizQuestion> questions =
                questionService.getQuestions(quizId);

        if (questions.isEmpty()) {
            return "redirect:/student/course/"
                    + quiz.getCourse().getId() + "/quizzes";
        }

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);

        return "take-quiz";
    }

    @PostMapping("/student/quiz/{quizId}/submit")
    public String submitQuiz(
            @PathVariable Long quizId,
            @RequestParam Map<String, String> answers,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        Quiz quiz = quizService.getQuizById(quizId);

        boolean enrolled = enrollmentRepository
                .existsByStudentAndCourseId(
                        student, quiz.getCourse().getId());

        if (!enrolled) {
            return "redirect:/courses";
        }

        List<QuizQuestion> questions =
                questionService.getQuestions(quizId);

        int score = 0;
        int totalMarks = 0;

        for (QuizQuestion question : questions) {

            totalMarks += question.getMarks();

            String selectedAnswer =
                    answers.get("answers[" + question.getId() + "]");

            if (selectedAnswer != null &&
                    selectedAnswer.equalsIgnoreCase(
                            question.getCorrectAnswer())) {

                score += question.getMarks();
            }
        }

        double percentage = totalMarks == 0
                ? 0
                : (score * 100.0) / totalMarks;

        QuizResult result = new QuizResult();

        result.setStudent(student);
        result.setQuiz(quiz);
        result.setScore(score);
        result.setTotalMarks(totalMarks);
        result.setPercentage(percentage);

        // Save quiz result
        resultService.saveResult(result);

        // Save student answers
        for (QuizQuestion question : questions) {

            String selectedAnswer =
                    answers.get("answers[" + question.getId() + "]");

            boolean isCorrect = selectedAnswer != null &&
                    selectedAnswer.equalsIgnoreCase(
                            question.getCorrectAnswer());

            QuizAnswer quizAnswer = new QuizAnswer();

            quizAnswer.setQuizResult(result);
            quizAnswer.setQuestion(question);

            quizAnswer.setSelectedAnswer(
                    selectedAnswer == null ? "Not answered" : selectedAnswer
            );

            quizAnswer.setCorrect(isCorrect);

            quizAnswer.setMarksAwarded(
                    isCorrect ? question.getMarks() : 0
            );

            answerService.saveAnswer(quizAnswer);
        }

        // Send notification after saving the result and answers
        notificationService.sendNotification(
                student,
                "Your quiz '" + quiz.getTitle()
                        + "' has been submitted. Your score is "
                        + score + "/" + totalMarks + "."
        );

        model.addAttribute("result", result);
        model.addAttribute("quiz", quiz);

        return "quiz-result";
    }
}
