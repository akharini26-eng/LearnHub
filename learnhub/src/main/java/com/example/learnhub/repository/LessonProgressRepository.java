
package com.example.learnhub.repository;

import com.example.learnhub.entity.LessonProgress;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Lesson;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonProgressRepository
        extends JpaRepository<LessonProgress, Long> {

    Optional<LessonProgress> findByStudentAndLesson(
            User student, Lesson lesson);

    List<LessonProgress> findByStudent(User student);

    List<LessonProgress> findByStudentAndCompletedTrue(User student);

    long countByStudentAndCompletedTrue(User student);
}
