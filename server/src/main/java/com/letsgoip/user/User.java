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

    static final int DEFAULT_DAILY_CARDS = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 로그인을 넣기 전에 만든 사용자는 null */
    @Column(unique = true)
    private String loginId;

    private String passwordHash;

    private String recoveryCodeHash;

    /** 아래 가입 정보는 받기 전에 만든 사용자라면 null */
    private String name;

    private LocalDate birthDate;

    private String region;

    @Column(unique = true)
    private String email;

    /** 필수 약관에 동의한 날 */
    private LocalDate termsAgreedDate;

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

    /** 현재 준비 상태. 고른 적이 없으면 null */
    @Enumerated(EnumType.STRING)
    private Stage stage;

    /** 하루 권장 카드 수. 고른 적이 없으면 null */
    private Integer dailyCards;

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

    public void changeProfile(String name, LocalDate birthDate, String region, String email,
                              LocalDate termsAgreedDate) {
        this.name = name;
        this.birthDate = birthDate;
        this.region = region;
        this.email = email;
        this.termsAgreedDate = termsAgreedDate;
    }

    public void changeAccount(String loginId, String name, LocalDate birthDate, String region, String email) {
        this.loginId = loginId;
        this.name = name;
        this.birthDate = birthDate;
        this.region = region;
        this.email = email;
    }

    public Stage getStage() {
        return stage == null ? Stage.BEFORE_START : stage;
    }

    public int getDailyCards() {
        return dailyCards == null ? DEFAULT_DAILY_CARDS : dailyCards;
    }

    public void changePlanSetting(Stage stage, int dailyCards) {
        this.stage = stage;
        this.dailyCards = dailyCards;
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
