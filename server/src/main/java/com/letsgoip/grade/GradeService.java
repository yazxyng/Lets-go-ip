package com.letsgoip.grade;

import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;

    /** 학기별로 묶어서 1학년 1학기부터 보여준다. 성적이 없는 학기는 넣지 않는다. */
    public List<SemesterResponse> getAll(User user) {
        return gradeRepository.findAllByUserIdOrderBySchoolYearAscSemesterAscIdAsc(user.getId()).stream()
                .map(GradeResponse::from)
                .collect(Collectors.groupingBy(grade -> List.of(grade.schoolYear(), grade.semester()),
                        LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> new SemesterResponse(entry.getKey().get(0), entry.getKey().get(1), entry.getValue()))
                .toList();
    }

    public GradeResponse add(User user, GradeRequest request) {
        return save(new Grade(user, request));
    }

    private GradeResponse save(Grade grade) {
        try {
            return GradeResponse.from(gradeRepository.saveAndFlush(grade));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "이 학기에 같은 과목이 이미 있어요.");
        }
    }
}
