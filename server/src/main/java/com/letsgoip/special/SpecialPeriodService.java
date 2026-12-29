package com.letsgoip.special;

import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SpecialPeriodService {

    private final SpecialPeriodRepository periodRepository;
    private final Clock clock;

    /** 이미 끝난 일정은 보여주지 않는다. */
    public List<SpecialPeriodResponse> getAll(User user) {
        LocalDate today = LocalDate.now(clock);
        return periodRepository.findAllByUserIdOrderByStartDateAscIdAsc(user.getId()).stream()
                .filter(period -> !period.getEndDate().isBefore(today))
                .map(SpecialPeriodResponse::from)
                .toList();
    }

    public SpecialPeriodResponse add(User user, SpecialPeriodRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "끝나는 날을 시작하는 날보다 뒤로 골라주세요.");
        }
        if (request.startDate().isBefore(LocalDate.now(clock)) || request.endDate().isAfter(user.getDeadline())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "특수 일정은 오늘부터 마감일 사이에서 골라주세요.");
        }
        return SpecialPeriodResponse.from(periodRepository.save(new SpecialPeriod(user, request)));
    }

    @Transactional
    public void remove(User user, Long id) {
        periodRepository.deleteByIdAndUserId(id, user.getId());
    }
}
