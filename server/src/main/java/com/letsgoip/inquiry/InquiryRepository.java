package com.letsgoip.inquiry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    long countByUserIdAndResolvedFalse(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Inquiry x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);
}
