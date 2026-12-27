package com.letsgoip.saved;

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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 관심 있어서 저장한 학교. 플래너 일정은 목표 학교의 마감일로만 계산한다. */
@Entity
@Table(name = "saved_schools", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "school_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SavedSchool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** schools.json의 id */
    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    /** 원서 접수 마감일. 사용자가 직접 넣으며, 아직 모르면 null */
    private LocalDate deadline;

    public SavedSchool(User user, Long schoolId) {
        this.user = user;
        this.schoolId = schoolId;
    }

    public void changeDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
