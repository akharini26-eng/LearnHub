
package com.example.learnhub.service;

import com.example.learnhub.entity.Certificate;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.Course;

import com.example.learnhub.repository.CertificateRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final NotificationService notificationService;

    public CertificateService(
            CertificateRepository certificateRepository,
            NotificationService notificationService) {

        this.certificateRepository = certificateRepository;
        this.notificationService = notificationService;
    }

    public Certificate issueCertificate(User student, Course course) {

        // Prevent duplicate certificates
        if (certificateRepository.existsByStudentAndCourse(student, course)) {
            return certificateRepository
                    .findByStudentAndCourse(student, course)
                    .orElseThrow();
        }

        Certificate certificate = new Certificate();

        certificate.setStudent(student);
        certificate.setCourse(course);

        certificate.setCertificateNumber(
                "LH-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );

        Certificate savedCertificate =
                certificateRepository.save(certificate);

        // Notify student after a new certificate is saved
        notificationService.sendNotification(
                student,
                "Congratulations! Your certificate for "
                        + course.getTitle()
                        + " has been issued successfully."
        );

        return savedCertificate;
    }

    public List<Certificate> getStudentCertificates(User student) {
        return certificateRepository
                .findByStudentOrderByIssuedAtDesc(student);
    }

    public Certificate getCertificateById(Long id) {
        return certificateRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Certificate not found"));
    }

    public Certificate verifyCertificate(String certificateNumber) {
        return certificateRepository
                .findByCertificateNumber(certificateNumber)
                .orElse(null);
    }
}
