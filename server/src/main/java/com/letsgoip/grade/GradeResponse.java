package com.letsgoip.grade;

/** @param score 원점수. 적지 않았으면 null */
public record GradeResponse(Long id, int schoolYear, int semester, String subject, Achievement achievement,
                            Integer score) {

    static GradeResponse from(Grade grade) {
        return new GradeResponse(grade.getId(), grade.getSchoolYear(), grade.getSemester(), grade.getSubject(),
                grade.getAchievement(), grade.getScore());
    }
}
