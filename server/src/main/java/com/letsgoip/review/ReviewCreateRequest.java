package com.letsgoip.review;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 이름이나 연락처는 받지 않는다. */
public record ReviewCreateRequest(
        @NotNull(message = "어떤 후기인지 골라주세요.") ReviewTopic topic,
        @NotBlank(message = "후기를 적어주세요.")
        @Size(max = Review.MAX_LENGTH, message = "후기는 1000자까지 쓸 수 있어요.") String content,
        Integer admissionYear) {
}
