package com.letsgoip.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 로그인을 넣기 전에 만든 사용자는 null */
    @Column(unique = true)
    private String loginId;

    private String passwordHash;

    private String recoveryCodeHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SchoolType schoolType;

    /** 목표 학교. schools.json의 id이며, 정하지 않았으면 null */
    private Long schoolId;

    private String department;

    /** 플래너를 시작한 날. 마감이 멀면 이날부터 카드 간격을 넓힌다. */
    @Column(nullable = false)
    private LocalDate startDate;

    /** 원서 접수 마감일 */
    @Column(nullable = false)
    private LocalDate deadline;

    public User(String loginId, String passwordHash, SchoolType schoolType, Long schoolId, String department,
                LocalDate startDate, LocalDate deadline) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.schoolType = schoolType;
        this.schoolId = schoolId;
        this.department = department;
        this.startDate = startDate;
        this.deadline = deadline;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void changeRecoveryCode(String recoveryCodeHash) {
        this.recoveryCodeHash = recoveryCodeHash;
    }

    public void changeSettings(SchoolType schoolType, Long schoolId, String department, LocalDate deadline) {
        this.schoolType = schoolType;
        this.schoolId = schoolId;
        this.department = department;
        this.deadline = deadline;
    }
}
