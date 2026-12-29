package com.letsgoip.photo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from UserPhoto x where x.userId = :userId")
    void deleteAllByUserId(Long userId);
}
