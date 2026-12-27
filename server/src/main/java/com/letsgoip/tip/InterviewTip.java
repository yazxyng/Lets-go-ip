package com.letsgoip.tip;

/** 면접 꿀팁. 내용은 resources/data/interview-tips.json에서 관리한다. */
public record InterviewTip(Long id, TipCategory category, String title, String content) {
}
