package com.letsgoip.note;

import com.letsgoip.card.Card;
import com.letsgoip.card.CardRepository;
import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final CardRepository cardRepository;
    private final NoteRepository noteRepository;

    /** 카드마다 메모는 하나다. 내용을 비워서 저장하면 메모를 지운다. */
    public void save(User user, Long cardId, String text) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "카드를 찾지 못했어요."));
        Optional<Note> note = noteRepository.findByUserIdAndCardId(user.getId(), cardId);
        if (text.isBlank()) {
            note.ifPresent(noteRepository::delete);
        } else if (note.isPresent()) {
            change(note.get(), text);
        } else {
            create(user, card, text);
        }
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> getAll(User user) {
        return noteRepository.findAllByUserIdOrderByCardId(user.getId()).stream().map(NoteResponse::from).toList();
    }

    /** 첫 저장이 동시에 두 번 오면 하나는 실패하므로, 먼저 저장된 메모의 내용을 바꾼다. */
    private void create(User user, Card card, String text) {
        try {
            noteRepository.saveAndFlush(new Note(user, card, text));
        } catch (DataIntegrityViolationException e) {
            change(noteRepository.findByUserIdAndCardId(user.getId(), card.getId()).orElseThrow(() -> e), text);
        }
    }

    private void change(Note note, String text) {
        note.changeText(text);
        noteRepository.save(note);
    }
}
