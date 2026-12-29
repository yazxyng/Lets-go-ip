package com.letsgoip.special;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** @param dailyCards 0이면 카드를 쉬고 1이면 하루 한 장만 한다. */
public record SpecialPeriodRequest(
        @NotBlank(message = "일정 이름을 적어주세요.")
        @Size(max = SpecialPeriod.MAX_NAME_LENGTH, message = "일정 이름은 20자까지 적을 수 있어요.") String name,
        @NotNull(message = "시작하는 날을 골라주세요.") LocalDate startDate,
        @NotNull(message = "끝나는 날을 골라주세요.") LocalDate endDate,
        @NotNull(message = "부담 조절을 골라주세요.")
        @Min(value = 0, message = "하루 카드 수는 0장이나 1장으로 골라주세요.")
        @Max(value = 1, message = "하루 카드 수는 0장이나 1장으로 골라주세요.") Integer dailyCards) {
}
