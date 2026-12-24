package com.letsgoip.plan;

import java.time.LocalDate;
import java.util.List;

/**
 * @param closed      마감일이 지났는지
 * @param limitRaised 남은 기간이 짧아 하루 장수를 평소보다 늘렸는지
 * @param days        카드가 있는 날. 지난 날에는 그날 완료한 카드가 들어 있다.
 * @param busyDays    쉬는 날
 * @param foldedCards 남은 기간에 맞춰 접어 둔 카드
 */
public record PlanResponse(LocalDate today, LocalDate startDate, LocalDate deadline, boolean closed,
                           boolean limitRaised, List<DayResponse> days, List<LocalDate> busyDays,
                           List<CardResponse> foldedCards) {

    public record DayResponse(LocalDate date, List<BundleResponse> bundles) {
    }
}
