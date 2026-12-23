
package com.example.learnhub.repository;

import com.example.learnhub.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByPublishedTrue();

    List<Course> findByInstructor(String instructor);

    long countByInstructor(String instructor);
}
