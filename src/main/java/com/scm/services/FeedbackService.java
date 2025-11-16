package com.scm.services;

import com.scm.entities.Feedback;
import java.util.List;

public interface FeedbackService {

    // Save feedback form data
    Feedback saveFeedback(Feedback feedback);

    // (Optional) Get all feedback entries
    List<Feedback> getAllFeedbacks();
}
