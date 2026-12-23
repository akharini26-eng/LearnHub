package com.example.learnhub.controller;

import com.example.learnhub.entity.Contact;
import com.example.learnhub.service.ContactService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping("/contact")
    public String submitContact(
            @ModelAttribute Contact contact,
            RedirectAttributes redirectAttributes) {

        contactService.saveMessage(contact);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your message has been submitted successfully!"
        );

        return "redirect:/contact";
    }
}