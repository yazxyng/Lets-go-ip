package com.letsgoip.saved;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedSchoolRepository extends JpaRepository<SavedSchool, Long> {

    boolean existsByUserIdAndSchoolId(Long userId, Long schoolId);

    void deleteByUserIdAndSchoolId(Long userId, Long schoolId);
}
