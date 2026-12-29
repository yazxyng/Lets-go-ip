package com.letsgoip.special;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SpecialPeriodRepository extends JpaRepository<SpecialPeriod, Long> {

    List<SpecialPeriod> findAllByUserIdOrderByStartDateAscIdAsc(Long userId);

    void deleteByIdAndUserId(Long id, Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SpecialPeriod x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
