package com.letsgoip.special;

import java.time.LocalDate;

public record SpecialPeriodResponse(Long id, String name, LocalDate startDate, LocalDate endDate, int dailyCards) {

    public static SpecialPeriodResponse from(SpecialPeriod period) {
        return new SpecialPeriodResponse(period.getId(), period.getName(), period.getStartDate(), period.getEndDate(),
                period.getDailyCards());
    }
}
