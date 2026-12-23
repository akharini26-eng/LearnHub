package com.example.learnhub.service;

import com.example.learnhub.entity.Contact;
import com.example.learnhub.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public Contact saveMessage(Contact contact) {
        return contactRepository.save(contact);
    }

    public List<Contact> getAllMessages() {
        return contactRepository.findAllByOrderBySubmittedAtDesc();
    }
}