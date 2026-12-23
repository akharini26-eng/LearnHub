
package com.example.learnhub.repository;

import com.example.learnhub.entity.Lesson;
import com.example.learnhub.entity.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseOrderByLessonOrderAsc(Course course);
    long countByCourse_Instructor(String instructor);

}
