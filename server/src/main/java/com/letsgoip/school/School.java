package com.letsgoip.school;

import com.letsgoip.user.SchoolType;

/**
 * 마이스터고·특성화고 정보. 내용은 resources/data/schools.json에서 관리한다.
 *
 * @param id        사용자의 목표 학교로 저장된다. 자료를 새로 받아도 기존 학교의 id는 바꾸지 않는다.
 * @param region    시·도 줄임말 (서울, 경기, 전남 등)
 * @param dormitory 기숙사 제공 여부. 학교가 입력하지 않았으면 null
 * @param schoolBus 통학버스 제공 여부. 학교가 입력하지 않았으면 null
 * @param phone     없으면 null
 */
public record School(Long id, String name, SchoolType type, SchoolCategory category, String region, String address,
                     Foundation foundation, Gender gender, Boolean dormitory, Boolean schoolBus, String phone,
                     String homepage) {
}
