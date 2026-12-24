package com.letsgoip.progress;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusyDayRepository extends JpaRepository<BusyDay, Long> {

    List<BusyDay> findAllByUserId(Long userId);
}
