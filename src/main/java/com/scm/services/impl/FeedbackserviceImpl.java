package com.scm.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.scm.entities.Feedback;
import com.scm.repositories.FeedbackRepository;
import com.scm.services.FeedbackService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeedbackserviceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;

    @Override
    public Feedback saveFeedback(Feedback feedback) {
        // Here you can add validation, logging, etc. if needed
        return feedbackRepository.save(feedback);
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }
}
