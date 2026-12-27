package com.letsgoip.grade;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findAllByUserIdOrderBySchoolYearAscSemesterAscIdAsc(Long userId);

    Optional<Grade> findByIdAndUserId(Long id, Long userId);

    void deleteByIdAndUserId(Long id, Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Grade x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
