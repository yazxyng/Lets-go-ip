package com.letsgoip.plan;

/** 카드가 없을 때 화면에서 이유에 맞는 말을 보여주기 위한 값 */
public enum TodayStatus {
    CARDS, // 오늘 카드가 있음
    REST, // 쉬는 날로 정한 날
    EMPTY, // 카드 간격이 넓어 비어 있는 날
    FINISHED, // 남은 카드가 없음
    CLOSED // 마감일이 지남
}
