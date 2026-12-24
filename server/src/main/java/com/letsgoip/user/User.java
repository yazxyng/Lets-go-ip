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

    @Column(nullable = false, unique = true)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SchoolType schoolType;

    private String department;

    /** 플래너를 시작한 날. 마감이 멀면 이날부터 카드 간격을 넓힌다. */
    @Column(nullable = false)
    private LocalDate startDate;

    /** 원서 접수 마감일 */
    @Column(nullable = false)
    private LocalDate deadline;

    public User(String token, SchoolType schoolType, String department, LocalDate startDate,
                LocalDate deadline) {
        this.token = token;
        this.schoolType = schoolType;
        this.department = department;
        this.startDate = startDate;
        this.deadline = deadline;
    }
}
