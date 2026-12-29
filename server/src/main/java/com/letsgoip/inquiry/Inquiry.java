package com.letsgoip.inquiry;

import com.letsgoip.school.School;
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
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 오류 제보와 문의. 팀이 DB에서 읽고 처리하면 resolved를 true로 바꾼다. (README 참고) */
@Entity
@Table(name = "inquiries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inquiry {

    static final int MAX_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InquiryType type;

    /** 어느 학교 이야기인지. 고르지 않았으면 null */
    private Long schoolId;

    /** 팀이 DB에서 어느 학교인지 알아보기 위한 값 */
    private String schoolName;

    @Column(nullable = false, length = MAX_LENGTH)
    private String content;

    @Column(nullable = false)
    private LocalDate createdDate;

    @Column(nullable = false)
    private boolean resolved;

    public Inquiry(User user, InquiryType type, School school, String content, LocalDate createdDate) {
        this.user = user;
        this.type = type;
        this.schoolId = school == null ? null : school.id();
        this.schoolName = school == null ? null : school.name();
        this.content = content;
        this.createdDate = createdDate;
    }
}
