package com.letsgoip.card;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 카드 원본. 내용은 resources/data/cards.json에서 관리한다. */
@Entity
@Table(name = "cards")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Card {

    @Id
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Track track;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    /** 마감 며칠 전에 할 카드인지 (D-30이면 30) */
    @Column(name = "d_day", nullable = false)
    private int daysBeforeDeadline;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String doneCriteria;

    /** 같은 값을 가진 필수 카드끼리 묶을 수 있다. 없으면 null */
    private String mergeGroup;

    private String tip;
}
