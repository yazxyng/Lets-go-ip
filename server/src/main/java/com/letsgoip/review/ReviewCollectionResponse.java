package com.letsgoip.review;

import java.time.LocalDate;
import java.util.List;

/** @param totalCount 조건에 맞는 공개된 후기 수 */
public record ReviewCollectionResponse(long totalCount, List<SchoolReview> reviews) {

    /** @param admissionYear 쓰지 않았으면 null */
    public record SchoolReview(Long id, Long schoolId, String schoolName, ReviewTopic topic, String content,
                               Integer admissionYear, LocalDate createdDate) {

        static SchoolReview from(Review review) {
            return new SchoolReview(review.getId(), review.getSchoolId(), review.getSchoolName(), review.getTopic(),
                    review.getContent(), review.getAdmissionYear(), review.getCreatedDate());
        }
    }
}
