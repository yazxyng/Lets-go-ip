package com.letsgoip.note;

import com.letsgoip.card.Track;

public record NoteResponse(Long cardId, Track track, String cardTitle, String text) {

    static NoteResponse from(Note note) {
        return new NoteResponse(note.getCard().getId(), note.getCard().getTrack(), note.getCard().getTitle(),
                note.getText());
    }
}
