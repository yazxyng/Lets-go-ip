package com.letsgoip.progress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.letsgoip.card.Card;
import com.letsgoip.card.CardRepository;
import com.letsgoip.note.Note;
import com.letsgoip.note.NoteRepository;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserRecordTest {

    static final LocalDate DAY = LocalDate.of(2026, 10, 1);

    @Autowired
    UserRepository userRepository;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    CompletionRepository completionRepository;
    @Autowired
    BusyDayRepository busyDayRepository;
    @Autowired
    NoteRepository noteRepository;

    User user;
    Card card;

    @BeforeEach
    void setUp() {
        user = userRepository.save(new User("tester", "hash", SchoolType.MEISTER, null, "소프트웨어과", DAY,
                DAY.plusDays(30)));
        card = cardRepository.findById(1L).orElseThrow();
    }

    @Test
    void 완료와_쉬는_날과_메모를_저장한다() {
        completionRepository.saveAndFlush(new Completion(user, card, DAY));
        busyDayRepository.saveAndFlush(new BusyDay(user, DAY));
        noteRepository.saveAndFlush(new Note(user, card, "메모"));

        assertThat(completionRepository.count()).isEqualTo(1);
        assertThat(busyDayRepository.count()).isEqualTo(1);
        assertThat(noteRepository.count()).isEqualTo(1);
    }

    @Test
    void 같은_카드는_한_번만_완료된다() {
        completionRepository.saveAndFlush(new Completion(user, card, DAY));

        assertThatThrownBy(() -> completionRepository.saveAndFlush(new Completion(user, card, DAY.plusDays(1))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void 같은_날은_한_번만_쉬는_날이_된다() {
        busyDayRepository.saveAndFlush(new BusyDay(user, DAY));

        assertThatThrownBy(() -> busyDayRepository.saveAndFlush(new BusyDay(user, DAY)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
