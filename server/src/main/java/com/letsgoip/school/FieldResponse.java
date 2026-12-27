package com.letsgoip.school;

/** @param schoolCount 이 분야의 학과가 있는 학교 수 */
public record FieldResponse(Field field, String label, long schoolCount) {
}
