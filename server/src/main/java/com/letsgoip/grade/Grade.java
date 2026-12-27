package com.letsgoip.grade;

import com.letsgoip.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 사용자가 적어 둔 과목 성적. 학교마다 계산법이 달라서 환산 점수는 만들지 않는다. */
@Entity
@Table(name = "grades",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "school_year", "semester", "subject"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Grade {

    static final int MAX_SUBJECT_LENGTH = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** 학년 (1~3) */
    @Column(name = "school_year", nullable = false)
    private int schoolYear;

    @Column(nullable = false)
    private int semester;

    @Column(nullable = false, length = MAX_SUBJECT_LENGTH)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Achievement achievement;

    /** 원점수. 적지 않았으면 null */
    private Integer score;

    public Grade(User user, GradeRequest request) {
        this.user = user;
        change(request);
    }

    public void change(GradeRequest request) {
        this.schoolYear = request.schoolYear();
        this.semester = request.semester();
        this.subject = request.subject().strip();
        this.achievement = request.achievement();
        this.score = request.score();
    }
}
