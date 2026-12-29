package com.letsgoip.interview;

import com.letsgoip.school.Field;

/**
 * 연습용 면접 질문. 실제 면접 문제를 옮기지 않는다. 내용은 resources/data/interview-questions.json에서 관리한다.
 *
 * @param id       사용자의 답변과 함께 저장된다. 질문을 고치거나 지워도 다른 질문에 다시 쓰지 않는다.
 * @param field    이 분야의 학과에만 보여준다. 모두에게 보여주는 질문이면 null
 * @param question {department}는 사용자가 정한 학과 이름으로 바뀐다. 학과마다 받침이 달라서 뒤에는 '에', '에서'처럼 바뀌지 않는 말만 쓴다.
 * @param tip      없으면 null
 */
public record InterviewQuestion(Long id, Field field, QuestionType type, String question, String tip) {
}
