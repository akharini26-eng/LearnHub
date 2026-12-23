
package com.example.learnhub.repository;

import com.example.learnhub.entity.Certificate;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CertificateRepository
        extends JpaRepository<Certificate, Long> {

    List<Certificate> findByStudentOrderByIssuedAtDesc(User student);

    Optional<Certificate> findByStudentAndCourse(
            User student, Course course);

    boolean existsByStudentAndCourse(User student, Course course);

    Optional<Certificate> findByCertificateNumber(String certificateNumber);
}
