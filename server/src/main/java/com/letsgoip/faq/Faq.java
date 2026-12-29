package com.letsgoip.faq;

/** 자주 묻는 질문. 내용은 resources/data/faqs.json에서 관리한다. */
public record Faq(Long id, String question, String answer) {
}
