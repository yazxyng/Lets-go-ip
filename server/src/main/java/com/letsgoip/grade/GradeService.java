package com.letsgoip.grade;

import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;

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
