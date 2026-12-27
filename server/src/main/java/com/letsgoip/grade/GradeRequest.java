package com.letsgoip.grade;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param score 원점수. 적지 않아도 된다. */
public record GradeRequest(
        @NotNull(message = "학년을 골라주세요.")
        @Min(value = 1, message = "학년은 1~3학년에서 골라주세요.")
        @Max(value = 3, message = "학년은 1~3학년에서 골라주세요.") Integer schoolYear,
        @NotNull(message = "학기를 골라주세요.")
        @Min(value = 1, message = "학기는 1학기나 2학기로 골라주세요.")
        @Max(value = 2, message = "학기는 1학기나 2학기로 골라주세요.") Integer semester,
        @NotBlank(message = "과목을 적어주세요.")
        @Size(max = Grade.MAX_SUBJECT_LENGTH, message = "과목은 20자까지 쓸 수 있어요.") String subject,
        @NotNull(message = "성취도를 골라주세요.") Achievement achievement,
        @Min(value = 0, message = "점수는 0~100 사이로 적어주세요.")
        @Max(value = 100, message = "점수는 0~100 사이로 적어주세요.") Integer score) {
}
