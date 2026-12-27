package com.letsgoip.saved;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SavedSchoolRepository extends JpaRepository<SavedSchool, Long> {

    List<SavedSchool> findAllByUserIdOrderByIdDesc(Long userId);

    boolean existsByUserIdAndSchoolId(Long userId, Long schoolId);

    void deleteByUserIdAndSchoolId(Long userId, Long schoolId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SavedSchool x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
