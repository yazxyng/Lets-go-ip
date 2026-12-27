package com.letsgoip.grade;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findAllByUserIdOrderBySchoolYearAscSemesterAscIdAsc(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Grade x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
