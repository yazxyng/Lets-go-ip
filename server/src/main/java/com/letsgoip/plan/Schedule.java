package com.letsgoip.plan;

import java.time.LocalDate;
import java.util.List;

/**
 * 계산된 일정
 *
 * @param days          카드가 있는 날만 날짜순으로 담는다. 오늘 완료한 카드도 오늘에 들어 있다.
 * @param foldedCardIds 이번 계산에서 접은 카드
 * @param dailyLimit    하루 최대 장수. 묶음은 한 장으로 센다.
 * @param closed        마감일이 지났는지
 */
public record Schedule(List<Day> days, List<Long> foldedCardIds, int dailyLimit, boolean closed) {

    /** 하루 장수를 평소보다 늘렸는지 */
    public boolean limitRaised() {
        return dailyLimit > Scheduler.DAILY_LIMIT;
    }

    public record Day(LocalDate date, List<Bundle> bundles) {
    }

    /** 한 장으로 보여줄 카드. 묶이지 않았으면 카드가 하나다. */
    public record Bundle(List<Long> cardIds) {
    }
}
