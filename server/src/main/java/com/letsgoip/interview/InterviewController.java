package com.letsgoip.interview;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/interview-questions")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @Operation(summary = "면접 모의 질문", description = "내 목표 학과에 맞는 연습용 질문과 적어 둔 답변을 준다. 실제 면접 문제가 아니다.")
    @GetMapping
    public InterviewResponse getQuestions(@RequestAttribute(TokenInterceptor.USER) User user) {
        return interviewService.getQuestions(user);
    }

    @Operation(summary = "답변 저장", description = "내용을 비워서 보내면 답변을 지운다.")
    @PutMapping("/{id}/answer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveAnswer(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id,
                           @Valid @RequestBody AnswerRequest request) {
        interviewService.saveAnswer(user, id, request.text());
    }
}
