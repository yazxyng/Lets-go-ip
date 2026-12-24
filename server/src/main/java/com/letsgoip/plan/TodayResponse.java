package com.letsgoip.plan;

import java.time.LocalDate;
import java.util.List;

/** @param limitRaised 남은 기간이 짧아 하루 장수를 평소보다 늘렸는지 */
public record TodayResponse(LocalDate date, TodayStatus status, boolean limitRaised, List<BundleResponse> bundles) {
}
