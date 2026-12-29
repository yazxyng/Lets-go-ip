package com.letsgoip.interview;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnswerRequest(
        @NotNull(message = "답변을 보내주세요.")
        @Size(max = InterviewAnswer.MAX_LENGTH, message = "답변은 " + InterviewAnswer.MAX_LENGTH + "자까지 쓸 수 있어요.")
        String text) {
}
