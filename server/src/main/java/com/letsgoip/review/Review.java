package com.letsgoip.review;

import com.letsgoip.school.School;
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

/** 선배 후기. 팀이 DB에서 읽어보고 approved를 true로 바꾸면 공개된다. (README 참고) */
@Entity
@Table(name = "reviews")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review {

    static final int MAX_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long schoolId;

    /** 팀이 DB에서 어느 학교 후기인지 알아보기 위한 값 */
    @Column(nullable = false)
    private String schoolName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewTopic topic;

    @Column(nullable = false, length = MAX_LENGTH)
    private String content;

    /** 입학 연도. 쓰지 않았으면 null */
    private Integer admissionYear;

    @Column(nullable = false)
    private LocalDate createdDate;

    @Column(nullable = false)
    private boolean approved;

    public Review(School school, ReviewTopic topic, String content, Integer admissionYear, LocalDate createdDate) {
        this.schoolId = school.id();
        this.schoolName = school.name();
        this.topic = topic;
        this.content = content;
        this.admissionYear = admissionYear;
        this.createdDate = createdDate;
    }
}
