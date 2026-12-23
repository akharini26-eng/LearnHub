package com.example.learnhub.controller;

import com.example.learnhub.entity.Certificate;
import com.example.learnhub.service.CertificateService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CertificateVerificationController {

    private final CertificateService certificateService;

    public CertificateVerificationController(
            CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/verify-certificate")
    public String verificationPage() {
        return "verify-certificate";
    }

    @PostMapping("/verify-certificate")
    public String verifyCertificate(
            @RequestParam String certificateNumber,
            Model model) {

        String number = certificateNumber.trim().toUpperCase();

        model.addAttribute("searchedNumber", number);

        if (number.isBlank()) {
            model.addAttribute("notFound", true);
            return "verify-certificate";
        }

        Certificate certificate =
                certificateService.verifyCertificate(number);

        if (certificate == null) {
            model.addAttribute("notFound", true);
        } else {
            model.addAttribute("certificate", certificate);
        }

        return "verify-certificate";
    }
}
