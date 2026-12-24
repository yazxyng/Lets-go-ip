package com.letsgoip.progress;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusyDayRepository extends JpaRepository<BusyDay, Long> {

    List<BusyDay> findAllByUserId(Long userId);

    boolean existsByUserIdAndDate(Long userId, LocalDate date);

    void deleteByUserIdAndDate(Long userId, LocalDate date);
}
