
package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Lesson;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.LessonRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;

    public LessonService(
            LessonRepository lessonRepository,
            CourseRepository courseRepository) {

        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
    }

    public Lesson addLesson(Long courseId, Lesson lesson) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                    new RuntimeException("Course not found"));

        lesson.setCourse(course);

        return lessonRepository.save(lesson);
    }

    public List<Lesson> getLessonsByCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                    new RuntimeException("Course not found"));

        return lessonRepository
                .findByCourseOrderByLessonOrderAsc(course);
    }

    public void deleteLesson(Long lessonId) {
        lessonRepository.deleteById(lessonId);
    }
}
