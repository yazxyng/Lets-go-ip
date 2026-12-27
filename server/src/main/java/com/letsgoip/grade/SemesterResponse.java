package com.letsgoip.grade;

import java.util.List;

public record SemesterResponse(int schoolYear, int semester, List<GradeResponse> grades) {
}
