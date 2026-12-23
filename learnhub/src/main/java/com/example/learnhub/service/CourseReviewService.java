
package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.CourseReview;
import com.example.learnhub.entity.User;
import com.example.learnhub.repository.CourseReviewRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseReviewService {

    private final CourseReviewRepository reviewRepository;

    public CourseReviewService(CourseReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public CourseReview addReview(
            User student,
            Course course,
            int rating,
            String comment) {

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        if (reviewRepository.existsByStudentAndCourse(student, course)) {
            throw new IllegalStateException(
                    "You have already reviewed this course"
            );
        }

        CourseReview review = new CourseReview();
        review.setStudent(student);
        review.setCourse(course);
        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    public List<CourseReview> getCourseReviews(Course course) {
        return reviewRepository.findByCourseOrderByCreatedAtDesc(course);
    }

    public Double getAverageRating(Course course) {
        Double average = reviewRepository.findAverageRatingByCourse(course);
        return average != null ? average : 0.0;
    }

    public long getReviewCount(Course course) {
        return reviewRepository.countByCourse(course);
    }
}
