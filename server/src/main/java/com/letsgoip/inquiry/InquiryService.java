package com.letsgoip.inquiry;

import com.letsgoip.global.ApiException;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolService;
import com.letsgoip.user.User;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InquiryService {

    /** 장난으로 DB가 가득 차지 않도록 한 사람이 확인을 기다릴 수 있는 수를 제한한다. */
    static final int MAX_WAITING = 10;

    private final InquiryRepository inquiryRepository;
    private final SchoolService schoolService;
    private final Clock clock;

    public void create(User user, InquiryRequest request) {
        School school = request.schoolId() == null ? null : schoolService.get(request.schoolId());
        if (inquiryRepository.countByUserIdAndResolvedFalse(user.getId()) >= MAX_WAITING) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "먼저 보내준 내용을 확인하고 있어요. 며칠 뒤에 다시 남겨주세요.");
        }
        inquiryRepository.save(
                new Inquiry(user, request.type(), school, request.content().strip(), LocalDate.now(clock)));
    }
}
