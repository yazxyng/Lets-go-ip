package com.letsgoip.inquiry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param schoolId 어느 학교 이야기인지. 비워도 된다. */
public record InquiryRequest(
        @NotNull(message = "제보인지 문의인지 골라주세요.") InquiryType type,
        Long schoolId,
        @NotBlank(message = "내용을 적어주세요.")
        @Size(max = Inquiry.MAX_LENGTH, message = "내용은 " + Inquiry.MAX_LENGTH + "자까지 쓸 수 있어요.") String content) {
}
