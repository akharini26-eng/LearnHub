
package com.example.learnhub.service;

import com.example.learnhub.entity.QuizAnswer;
import com.example.learnhub.entity.QuizResult;
import com.example.learnhub.repository.QuizAnswerRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizAnswerService {

    private final QuizAnswerRepository answerRepository;

    public QuizAnswerService(QuizAnswerRepository answerRepository) {
        this.answerRepository = answerRepository;
    }

    public QuizAnswer saveAnswer(QuizAnswer answer) {
        return answerRepository.save(answer);
    }

    public List<QuizAnswer> getAnswersByResult(QuizResult result) {
        return answerRepository.findByQuizResult(result);
    }
}
