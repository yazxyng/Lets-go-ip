package com.letsgoip.auth;

import com.letsgoip.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 로그인한 기기 하나. DB가 새어 나가도 로그인할 수 없도록 토큰 대신 해시를 저장한다. */
@Entity
@Table(name = "login_sessions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** 이날까지 쓸 수 있다. */
    @Column(nullable = false)
    private LocalDate expiresOn;

    public LoginSession(String tokenHash, User user, LocalDate expiresOn) {
        this.tokenHash = tokenHash;
        this.user = user;
        this.expiresOn = expiresOn;
    }
}
