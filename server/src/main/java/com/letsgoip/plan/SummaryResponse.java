package com.letsgoip.plan;

import java.time.LocalDate;

/**
 * 홈과 마이페이지의 준비 요약. 남은 개수를 앞세우지 않도록 한 것과 다음 카드를 준다.
 *
 * @param stars 필수 카드를 해낸 만큼 채우는 별. 1~5개이고, 필수 카드를 모두 하면 5개다.
 * @param specialPeriod 오늘이 들어 있는 특수 일정의 이름. 없으면 null
 */
public record SummaryResponse(LocalDate today, LocalDate deadline, int stars, String specialPeriod, Preparation application, Preparation interview) {

    /**
     * @param doneCount  지금까지 완료한 카드 수
     * @param totalCount 완료한 카드와 일정에 있는 카드를 더한 수. 접어 둔 카드는 세지 않는다.
     * @param nextCard   다음에 할 카드. 없으면 null
     */
    public record Preparation(int doneCount, int totalCount, CardResponse nextCard) {
    }
}
