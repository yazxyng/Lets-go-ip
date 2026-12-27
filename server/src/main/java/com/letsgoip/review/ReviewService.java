package com.letsgoip.review;

import com.letsgoip.global.ApiException;
import com.letsgoip.review.ReviewCollectionResponse.SchoolReview;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    /** 로그인 없이 쓸 수 있어서, 장난으로 DB가 가득 차지 않도록 학교마다 확인을 기다리는 후기 수를 제한한다. */
    static final int MAX_WAITING = 30;
    static final int MAX_PAGE_SIZE = 50;
    static final int FIRST_ADMISSION_YEAR = 1950;

    private final ReviewRepository reviewRepository;
    private final SchoolService schoolService;
    private final Clock clock;

    /** 공개된 후기만 최신순으로 보여준다. */
    public List<ReviewResponse> getApproved(Long schoolId, ReviewTopic topic) {
        schoolService.get(schoolId);
        return reviewRepository.findAllBySchoolIdAndApprovedTrueOrderByIdDesc(schoolId).stream()
                .filter(review -> topic == null || review.getTopic() == topic)
                .map(ReviewResponse::from)
                .toList();
    }

    /** 모든 학교의 공개된 후기를 최신순으로 나눠서 보여준다. */
    public ReviewCollectionResponse getAllApproved(ReviewTopic topic, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "한 번에 " + MAX_PAGE_SIZE + "개까지 볼 수 있어요.");
        }
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Review> reviews = topic == null
                ? reviewRepository.findAllByApprovedTrueOrderByIdDesc(pageRequest)
                : reviewRepository.findAllByApprovedTrueAndTopicOrderByIdDesc(topic, pageRequest);
        return new ReviewCollectionResponse(reviews.getTotalElements(),
                reviews.stream().map(SchoolReview::from).toList());
    }

    public void create(Long schoolId, ReviewCreateRequest request) {
        School school = schoolService.get(schoolId);
        LocalDate today = LocalDate.now(clock);
        Integer year = request.admissionYear();
        // 합격하고 입학을 기다리는 사람도 쓸 수 있다.
        if (year != null && (year < FIRST_ADMISSION_YEAR || year > today.getYear() + 1)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "입학 연도를 다시 확인해 주세요.");
        }
        if (reviewRepository.countBySchoolIdAndApprovedFalse(schoolId) >= MAX_WAITING) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "먼저 온 후기를 확인하고 있어요. 며칠 뒤에 다시 남겨주세요.");
        }
        reviewRepository.save(new Review(school, request.topic(), request.content().strip(), year, today));
    }
}
