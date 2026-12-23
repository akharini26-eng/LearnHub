
package com.example.learnhub.service;

import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.Course;
import com.example.learnhub.repository.QuizRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final CourseService courseService;

    public QuizService(QuizRepository quizRepository,
                       CourseService courseService) {
        this.quizRepository = quizRepository;
        this.courseService = courseService;
    }

    public Quiz createQuiz(Long courseId, Quiz quiz) {

        Course course = courseService.getCourseById(courseId)
                .orElseThrow(() ->
                    new RuntimeException("Course not found"));

        quiz.setCourse(course);

        return quizRepository.save(quiz);
    }

    public List<Quiz> getQuizzesByCourse(Long courseId) {

        Course course = courseService.getCourseById(courseId)
                .orElseThrow(() ->
                    new RuntimeException("Course not found"));

        return quizRepository.findByCourse(course);
    }

    public Quiz getQuizById(Long quizId) {

        return quizRepository.findById(quizId)
                .orElseThrow(() ->
                    new RuntimeException("Quiz not found"));
    }

    public void deleteQuiz(Long quizId) {
        quizRepository.deleteById(quizId);
    }
}
