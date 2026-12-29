package com.letsgoip.special;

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
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 시험 기간처럼 카드를 쉬거나 하루 한 장만 하는 기간 */
@Entity
@Table(name = "special_periods")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpecialPeriod {

    static final int MAX_NAME_LENGTH = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** 마지막 날. 이날도 기간에 들어간다. */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /** 하루 카드 수. 0이면 쉬고 1이면 한 장만 한다. */
    @Column(name = "daily_cards", nullable = false)
    private int dailyCards;

    public SpecialPeriod(User user, SpecialPeriodRequest request) {
        this.user = user;
        this.name = request.name().strip();
        this.startDate = request.startDate();
        this.endDate = request.endDate();
        this.dailyCards = request.dailyCards();
    }

    public boolean isRest() {
        return dailyCards == 0;
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public Stream<LocalDate> dates() {
        return startDate.datesUntil(endDate.plusDays(1));
    }
}
