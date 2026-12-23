
package com.example.learnhub.repository;

import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCourse(Course course);
    long countByCourse_Instructor(String instructor);

}
