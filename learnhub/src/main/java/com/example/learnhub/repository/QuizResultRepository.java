
package com.example.learnhub.repository;

import com.example.learnhub.entity.QuizResult;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.QuizResult;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizResultRepository
        extends JpaRepository<QuizResult, Long> {

    List<QuizResult> findByStudentOrderBySubmittedAtDesc(User student);

    List<QuizResult> findByQuizOrderBySubmittedAtDesc(Quiz quiz);
    List<QuizResult> findByQuiz_Course_InstructorOrderBySubmittedAtDesc(
            String instructor
    );

}
