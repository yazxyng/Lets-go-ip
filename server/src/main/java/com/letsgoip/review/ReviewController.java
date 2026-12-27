package com.letsgoip.review;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 선배는 플래너를 쓰지 않으므로 토큰 없이 쓸 수 있다. */
@RestController
@RequestMapping("/schools/{schoolId}/reviews")
@RequiredArgsConstructor
@SecurityRequirements
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "선배 후기 보기", description = "팀이 확인해 공개한 후기만 최신순으로 준다. topic은 선택이다.")
    @GetMapping
    public List<ReviewResponse> getApproved(@PathVariable Long schoolId,
                                            @RequestParam(required = false) ReviewTopic topic) {
        return reviewService.getApproved(schoolId, topic);
    }

    @Operation(summary = "선배 후기 쓰기", description = "바로 공개되지 않는다. 화면에서 확인 후 올라간다고 안내한다.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@PathVariable Long schoolId, @Valid @RequestBody ReviewCreateRequest request) {
        reviewService.create(schoolId, request);
    }
}
