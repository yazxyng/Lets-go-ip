package com.letsgoip.review;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@SecurityRequirements
public class ReviewCollectionController {

    private final ReviewService reviewService;

    @Operation(summary = "모든 학교의 선배 후기", description = "팀이 확인해 공개한 후기만 최신순으로 준다. topic은 선택이다.")
    @GetMapping("/reviews")
    public ReviewCollectionResponse getAll(@RequestParam(required = false) ReviewTopic topic,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return reviewService.getAllApproved(topic, page, size);
    }
}
