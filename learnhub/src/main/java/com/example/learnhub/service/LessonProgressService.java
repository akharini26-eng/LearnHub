
package com.example.learnhub.service;

import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Lesson;
import com.example.learnhub.entity.LessonProgress;

import com.example.learnhub.repository.LessonProgressRepository;
import com.example.learnhub.repository.LessonRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LessonProgressService {

    private final LessonProgressRepository progressRepository;
    private final LessonRepository lessonRepository;
    private final CertificateService certificateService;

    public LessonProgressService(
            LessonProgressRepository progressRepository,
            LessonRepository lessonRepository,
            CertificateService certificateService) {

        this.progressRepository = progressRepository;
        this.lessonRepository = lessonRepository;
        this.certificateService = certificateService;
    }

    @Transactional
    public void markCompleted(User student, Long lessonId) {

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() ->
                        new RuntimeException("Lesson not found"));

        LessonProgress progress =
                progressRepository.findByStudentAndLesson(student, lesson)
                .orElseGet(() -> {
                    LessonProgress newProgress = new LessonProgress();
                    newProgress.setStudent(student);
                    newProgress.setLesson(lesson);
                    return newProgress;
                });

        progress.setCompleted(true);
        progressRepository.save(progress);

        // Get all lessons in this course
        List<Lesson> courseLessons =
                lessonRepository.findByCourseOrderByLessonOrderAsc(
                        lesson.getCourse());

        // Get completed lessons for this student
        Set<Long> completedLessonIds =
                progressRepository.findByStudentAndCompletedTrue(student)
                        .stream()
                        .map(p -> p.getLesson().getId())
                        .collect(Collectors.toSet());

        // Check whether every lesson is completed
        boolean allCompleted = !courseLessons.isEmpty()
                && courseLessons.stream()
                .allMatch(courseLesson ->
                        completedLessonIds.contains(courseLesson.getId()));

        // Issue certificate automatically
        if (allCompleted) {
            certificateService.issueCertificate(
                    student, lesson.getCourse());
        }
    }

    public List<LessonProgress> getStudentProgress(User student) {
        return progressRepository.findByStudent(student);
    }

    public long getCompletedLessons(User student) {
        return progressRepository.countByStudentAndCompletedTrue(student);
    }
}
