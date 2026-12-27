package com.letsgoip.saved;

import com.letsgoip.global.ApiException;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolService;
import com.letsgoip.school.SchoolStore;
import com.letsgoip.school.SchoolSummary;
import com.letsgoip.user.User;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 같은 요청이 여러 번 와도 결과가 같다. */
@Service
@RequiredArgsConstructor
public class SavedSchoolService {

    private final SavedSchoolRepository savedSchoolRepository;
    private final SchoolService schoolService;
    private final SchoolStore schoolStore;
    private final Clock clock;

    /** 마감이 가까운 학교부터, 마감일을 모르거나 지난 학교는 뒤에 최근에 저장한 순서로 보여준다. */
    public List<SavedSchoolResponse> getAll(User user) {
        return savedSchoolRepository.findAllByUserIdOrderByIdDesc(user.getId()).stream()
                .flatMap(saved -> schoolStore.findById(saved.getSchoolId())
                        .map(school -> toResponse(user, school, saved.getDeadline())).stream())
                .sorted(Comparator.comparingLong(saved ->
                        saved.daysLeft() == null || saved.daysLeft() < 0 ? Long.MAX_VALUE : saved.daysLeft()))
                .toList();
    }

    /** 저장하지 않은 학교도 볼 수 있다. */
    public SchoolStatusResponse getStatus(User user, Long schoolId) {
        School school = schoolService.get(schoolId);
        Optional<SavedSchool> saved = savedSchoolRepository.findByUserIdAndSchoolId(user.getId(), schoolId);
        SavedSchoolResponse response = toResponse(user, school, saved.map(SavedSchool::getDeadline).orElse(null));
        return new SchoolStatusResponse(saved.isPresent(), response.target(), response.deadline(),
                response.daysLeft());
    }

    private SavedSchoolResponse toResponse(User user, School school, LocalDate savedDeadline) {
        boolean target = school.id().equals(user.getSchoolId());
        LocalDate deadline = target ? user.getDeadline() : savedDeadline;
        Long daysLeft = deadline == null ? null : ChronoUnit.DAYS.between(LocalDate.now(clock), deadline);
        return new SavedSchoolResponse(SchoolSummary.from(school), target, deadline, daysLeft);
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

    /** 목표 학교는 플래너 마감일을 그대로 쓴다. 마감일이 두 개가 되어 서로 달라지지 않게 하기 위해서다. */
    @Transactional
    public void changeDeadline(User user, Long schoolId, LocalDate deadline) {
        if (schoolId.equals(user.getSchoolId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "목표 학교의 마감일은 내 설정에서 바꿔주세요.");
        }
        if (deadline != null && deadline.isBefore(LocalDate.now(clock))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "마감일은 오늘이나 그 이후로 골라주세요.");
        }
        savedSchoolRepository.findByUserIdAndSchoolId(user.getId(), schoolId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "학교를 먼저 저장해 주세요."))
                .changeDeadline(deadline);
    }

    @Transactional
    public void remove(User user, Long schoolId) {
        savedSchoolRepository.deleteByUserIdAndSchoolId(user.getId(), schoolId);
    }
}
