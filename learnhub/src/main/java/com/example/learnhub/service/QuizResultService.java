
package com.example.learnhub.service;

import com.example.learnhub.entity.QuizResult;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Quiz;

import com.example.learnhub.repository.QuizResultRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizResultService {

    private final QuizResultRepository resultRepository;

    public QuizResultService(QuizResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    public QuizResult saveResult(QuizResult result) {
        return resultRepository.save(result);
    }

    public List<QuizResult> getStudentResults(User student) {
        return resultRepository.findByStudentOrderBySubmittedAtDesc(student);
    }

    public List<QuizResult> getQuizResults(Quiz quiz) {
        return resultRepository.findByQuizOrderBySubmittedAtDesc(quiz);
    }

    public QuizResult getResultById(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz result not found"));
    }
}
