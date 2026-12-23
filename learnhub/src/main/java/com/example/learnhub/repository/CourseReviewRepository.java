package com.example.learnhub.repository;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.CourseReview;
import com.example.learnhub.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {

    List<CourseReview> findByCourseOrderByCreatedAtDesc(Course course);

    Optional<CourseReview> findByStudentAndCourse(User student, Course course);

    boolean existsByStudentAndCourse(User student, Course course);

    @Query("SELECT AVG(r.rating) FROM CourseReview r WHERE r.course = :course")
    Double findAverageRatingByCourse(@Param("course") Course course);

    long countByCourse(Course course);
}