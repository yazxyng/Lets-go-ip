package com.letsgoip.progress;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CompletionRepository extends JpaRepository<Completion, Long> {

    List<Completion> findAllByUserId(Long userId);

    boolean existsByUserIdAndCardId(Long userId, Long cardId);

    void deleteByUserIdAndCardId(Long userId, Long cardId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Completion x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
