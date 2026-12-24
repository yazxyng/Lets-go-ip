package com.letsgoip.progress;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompletionRepository extends JpaRepository<Completion, Long> {

    List<Completion> findAllByUserId(Long userId);

    boolean existsByUserIdAndCardId(Long userId, Long cardId);

    void deleteByUserIdAndCardId(Long userId, Long cardId);
}
