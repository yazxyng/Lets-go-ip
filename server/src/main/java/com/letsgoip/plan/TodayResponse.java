package com.letsgoip.plan;

import com.letsgoip.card.Card;
import com.letsgoip.card.Track;
import java.time.LocalDate;
import java.util.List;

/**
 * @param limitRaised 남은 기간이 짧아 하루 장수를 평소보다 늘렸는지
 * @param bundles     한 장으로 보여줄 카드 묶음
 */
public record TodayResponse(LocalDate date, TodayStatus status, boolean limitRaised, List<BundleResponse> bundles) {

    public record BundleResponse(List<CardResponse> cards) {
    }

    public record CardResponse(Long id, Track track, String title, String doneCriteria, String tip, boolean done) {

        static CardResponse of(Card card, boolean done) {
            return new CardResponse(card.getId(), card.getTrack(), card.getTitle(), card.getDoneCriteria(),
                    card.getTip(), done);
        }
    }
}
