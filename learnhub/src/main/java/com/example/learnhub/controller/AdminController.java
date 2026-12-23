package com.example.learnhub.controller;

import com.example.learnhub.service.ContactService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ContactService contactService;

    public AdminController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/contact-messages")
    public String viewContactMessages(Model model) {

        model.addAttribute(
                "messages",
                contactService.getAllMessages()
        );

        return "admin-contact-messages";
    }
}