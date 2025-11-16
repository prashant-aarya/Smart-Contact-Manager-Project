package com.scm.services;

import com.scm.entities.ContactMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.scm.repositories.ContactMessageRepository;

@Service
public class ContactMessageService {

    @Autowired
    private ContactMessageRepository repo;

    @Autowired
    private JavaMailSender mailSender;

    public void processMessage(ContactMessage contact) {
        // 💾 Save to database
        repo.save(contact);

        // ✉️ Send Email Notification to owner
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo("import.prashantarya@gmail.com"); // Owner email
        message.setSubject("New Contact Message from " + contact.getName());
        message.setText(
                "Name: " + contact.getName() + "\n" +
                "Email: " + contact.getEmail() + "\n\n" +
                "Message:\n" + contact.getMessage()
        );

        // ✅ Important: Reply directly to user
        message.setReplyTo(contact.getEmail());

        mailSender.send(message);
    }
}

