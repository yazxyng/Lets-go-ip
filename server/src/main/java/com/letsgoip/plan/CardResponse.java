package com.letsgoip.plan;

import com.letsgoip.card.Card;
import com.letsgoip.card.Track;

public record CardResponse(Long id, Track track, String title, String doneCriteria, String tip, boolean done) {

    static CardResponse of(Card card, boolean done) {
        return new CardResponse(card.getId(), card.getTrack(), card.getTitle(), card.getDoneCriteria(),
                card.getTip(), done);
    }
}
