
package com.example.learnhub.repository;

import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.QuizQuestion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository
        extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByQuiz(Quiz quiz);

    void deleteByQuiz(Quiz quiz);
}
