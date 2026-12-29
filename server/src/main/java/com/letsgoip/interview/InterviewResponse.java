package com.letsgoip.interview;

import java.util.List;

/** @param department 질문을 맞춘 학과. 아직 정하지 않았으면 null이고, 모두에게 보여주는 질문만 들어 있다. */
public record InterviewResponse(String department, List<QuestionResponse> questions) {

    /** @param answer 아직 적지 않았으면 null */
    public record QuestionResponse(Long id, String type, String question, String tip, String followUp, String answer) {
    }
}
