package com.letsgoip.school;

import com.letsgoip.user.SchoolType;
import java.util.List;

/**
 * 마이스터고·특성화고 정보. 내용은 resources/data/schools.json에서 관리한다.
 *
 * @param id        사용자의 목표 학교로 저장된다. 자료를 새로 받아도 기존 학교의 id는 바꾸지 않는다.
 * @param region    시·도 줄임말 (서울, 경기, 전남 등)
 * @param dormitory 기숙사 제공 여부. 학교가 입력하지 않았으면 null
 * @param schoolBus 통학버스 제공 여부. 학교가 입력하지 않았으면 null
 * @param phone     없으면 null
 * @param departments 2026학년도에 신입생 반이 있는 학과. 1학년을 공통과정으로 뽑는 학교는 2·3학년 학과를 쓴다.
 */
public record School(Long id, String name, SchoolType type, SchoolCategory category, String region, String address,
                     Foundation foundation, Gender gender, Boolean dormitory, Boolean schoolBus, String phone,
                     String homepage, List<String> departments) {

    boolean hasField(Field field) {
        return departments.stream().anyMatch(field::matches);
    }
}
