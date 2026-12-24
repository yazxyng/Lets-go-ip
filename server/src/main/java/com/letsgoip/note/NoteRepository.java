package com.letsgoip.note;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {

    Optional<Note> findByUserIdAndCardId(Long userId, Long cardId);

    @EntityGraph(attributePaths = "card")
    List<Note> findAllByUserIdOrderByCardId(Long userId);
}
