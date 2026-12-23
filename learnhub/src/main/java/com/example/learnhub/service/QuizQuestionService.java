
package com.example.learnhub.service;

import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.QuizQuestion;
import com.example.learnhub.repository.QuizQuestionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizQuestionService {

    private final QuizQuestionRepository questionRepository;
    private final QuizService quizService;

    public QuizQuestionService(
            QuizQuestionRepository questionRepository,
            QuizService quizService) {

        this.questionRepository = questionRepository;
        this.quizService = quizService;
    }

    public QuizQuestion addQuestion(Long quizId, QuizQuestion question) {

        Quiz quiz = quizService.getQuizById(quizId);

        question.setQuiz(quiz);

        return questionRepository.save(question);
    }

    public List<QuizQuestion> getQuestions(Long quizId) {

        Quiz quiz = quizService.getQuizById(quizId);

        return questionRepository.findByQuiz(quiz);
    }

    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }
}
