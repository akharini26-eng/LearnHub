
package com.example.learnhub.repository;

import com.example.learnhub.entity.Enrollment;
import com.example.learnhub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudent(User student);

    boolean existsByStudentAndCourseId(User student, Long courseId);
    long count();
    long countByCourse_Instructor(String instructor);
}
