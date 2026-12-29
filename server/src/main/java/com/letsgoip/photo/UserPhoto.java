package com.letsgoip.photo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 프로필 사진. 요청마다 읽는 users가 무거워지지 않게 따로 둔다. */
@Entity
@Table(name = "user_photos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserPhoto {

    /** 화면에서 360x480으로 줄여서 보내므로 보통 50KB 안팎이다. */
    static final int MAX_BYTES = 150_000;

    @Id
    private Long userId;

    @Column(nullable = false, length = MAX_BYTES)
    private byte[] image;

    public UserPhoto(Long userId, byte[] image) {
        this.userId = userId;
        this.image = image;
    }
}
