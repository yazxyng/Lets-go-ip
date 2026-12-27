package com.letsgoip.saved;

import com.letsgoip.school.SchoolService;
import com.letsgoip.school.SchoolStore;
import com.letsgoip.school.SchoolSummary;
import com.letsgoip.user.User;
import java.util.List;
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
    private final SchoolStore schoolStore;

    /** 최근에 저장한 학교부터 보여준다. */
    public List<SavedSchoolResponse> getAll(User user) {
        return savedSchoolRepository.findAllByUserIdOrderByIdDesc(user.getId()).stream()
                .flatMap(saved -> schoolStore.findById(saved.getSchoolId()).stream())
                .map(school -> new SavedSchoolResponse(SchoolSummary.from(school),
                        school.id().equals(user.getSchoolId())))
                .toList();
    }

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
