package com.scm.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.scm.entities.Feedback;
import com.scm.services.FeedbackService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/feedback")
    public String showFeedbackForm(Model model) {
        model.addAttribute("feed", new Feedback());
        return "feedback"; // feedback.html (Tailwind wala form)
    }

    @PostMapping("/feedback")
    public String submitFeedback(@ModelAttribute("feed") Feedback feedback, Model model) {
        System.out.println("Recieve Feedback : "+feedback);
        feedbackService.saveFeedback(feedback);
        model.addAttribute("message", "Thank you! Your feedback has been submitted successfully.");
        model.addAttribute("feedback", new Feedback());
        return "feedback"; // same page reload with success message
    }
}
