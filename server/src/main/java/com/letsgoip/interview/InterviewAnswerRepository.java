package com.letsgoip.interview;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {

    List<InterviewAnswer> findAllByUserId(Long userId);

    Optional<InterviewAnswer> findByUserIdAndQuestionId(Long userId, Long questionId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from InterviewAnswer x where x.userId = :userId")
    void deleteAllByUserId(Long userId);
}
