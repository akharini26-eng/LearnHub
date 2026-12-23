
package com.example.learnhub.repository;

import com.example.learnhub.entity.QuizAnswer;
import com.example.learnhub.entity.QuizResult;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizAnswerRepository
        extends JpaRepository<QuizAnswer, Long> {

    List<QuizAnswer> findByQuizResult(QuizResult quizResult);
}
