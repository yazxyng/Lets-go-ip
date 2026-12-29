package com.letsgoip.interview;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 질문의 종류와, 답한 뒤에 이어서 물어볼 꼬리 질문 */
@Getter
@RequiredArgsConstructor
public enum QuestionType {
    MOTIVE("지원동기", "그렇게 생각하게 된 계기를 하나 더 말해줄 수 있나요?"),
    MAJOR("전공 관심", "그것을 더 알아보려고 해본 일이 있나요?"),
    EXPERIENCE("나의 경험", "그 경험이 우리 학교에서 어떻게 도움이 될까요?"),
    SITUATION("상황", "그래도 잘 해결되지 않으면 어떻게 할 건가요?"),
    OPINION("내 생각", "그렇게 생각한 이유는 무엇인가요?");

    private final String label;
    private final String followUp;
}
