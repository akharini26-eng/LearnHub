
package com.example.learnhub.controller;

import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.service.CertificateService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class CertificateController {

    private final UserRepository userRepository;
    private final CertificateService certificateService;

    public CertificateController(
            UserRepository userRepository,
            CertificateService certificateService) {

        this.userRepository = userRepository;
        this.certificateService = certificateService;
    }

    @GetMapping("/my-certificates")
    public String myCertificates(
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        model.addAttribute(
                "certificates",
                certificateService.getStudentCertificates(student)
        );

        model.addAttribute("studentName", student.getFullName());

        return "my-certificates";
    }

    @GetMapping("/certificate/{id}")
    public String viewCertificate(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"STUDENT".equals(student.getRole())) {
            return "redirect:/dashboard";
        }

        var certificate = certificateService.getCertificateById(id);

        // Students can only view their own certificates
        if (!certificate.getStudent().getId().equals(student.getId())) {
            return "redirect:/my-certificates";
        }

        model.addAttribute("certificate", certificate);

        return "certificate-view";
    }

}
