package com.letsgoip.saved;

import com.letsgoip.school.SchoolService;
import com.letsgoip.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 같은 요청이 여러 번 와도 결과가 같다. */
@Service
@RequiredArgsConstructor
public class SavedSchoolService {

    private final SavedSchoolRepository savedSchoolRepository;
    private final SchoolService schoolService;

    public void save(User user, Long schoolId) {
        schoolService.get(schoolId);
        if (savedSchoolRepository.existsByUserIdAndSchoolId(user.getId(), schoolId)) {
            return;
        }
        try {
            savedSchoolRepository.saveAndFlush(new SavedSchool(user, schoolId));
        } catch (DataIntegrityViolationException e) {
            // 버튼을 연달아 눌러 이미 저장됨
        }
    }

    @Transactional
    public void remove(User user, Long schoolId) {
        savedSchoolRepository.deleteByUserIdAndSchoolId(user.getId(), schoolId);
    }
}
