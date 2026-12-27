package com.letsgoip.review;

import java.time.LocalDate;

/** @param admissionYear 쓰지 않았으면 null */
public record ReviewResponse(Long id, ReviewTopic topic, String content, Integer admissionYear,
                             LocalDate createdDate) {

    static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getId(), review.getTopic(), review.getContent(), review.getAdmissionYear(),
                review.getCreatedDate());
    }
}
