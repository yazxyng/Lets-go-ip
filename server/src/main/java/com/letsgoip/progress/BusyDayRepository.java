package com.letsgoip.progress;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface BusyDayRepository extends JpaRepository<BusyDay, Long> {

    List<BusyDay> findAllByUserId(Long userId);

    boolean existsByUserIdAndDate(Long userId, LocalDate date);

    void deleteByUserIdAndDateBetween(Long userId, LocalDate from, LocalDate to);

    void deleteByUserIdAndDate(Long userId, LocalDate date);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from BusyDay x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
