package com.letsgoip.user;

import com.letsgoip.auth.AuthService;
import com.letsgoip.auth.SessionService;
import com.letsgoip.grade.GradeRepository;
import com.letsgoip.inquiry.InquiryRepository;
import com.letsgoip.interview.InterviewAnswerRepository;
import com.letsgoip.note.NoteRepository;
import com.letsgoip.photo.UserPhotoRepository;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.saved.SavedSchoolRepository;
import com.letsgoip.special.SpecialPeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 회원 탈퇴. 사용자와 이어진 기록을 모두 지운다. 선배 후기는 누가 썼는지 저장하지 않으므로 남는다. */
@Service
@RequiredArgsConstructor
public class WithdrawalService {

    private final AuthService authService;
    private final SessionService sessionService;
    private final CompletionRepository completionRepository;
    private final BusyDayRepository busyDayRepository;
    private final SpecialPeriodRepository periodRepository;
    private final NoteRepository noteRepository;
    private final InterviewAnswerRepository answerRepository;
    private final SavedSchoolRepository savedSchoolRepository;
    private final GradeRepository gradeRepository;
    private final InquiryRepository inquiryRepository;
    private final UserPhotoRepository photoRepository;
    private final UserRepository userRepository;

    @Transactional
    public void withdraw(User user, String password) {
        authService.checkPassword(user, password);
        completionRepository.deleteAllByUserId(user.getId());
        busyDayRepository.deleteAllByUserId(user.getId());
        periodRepository.deleteAllByUserId(user.getId());
        noteRepository.deleteAllByUserId(user.getId());
        answerRepository.deleteAllByUserId(user.getId());
        savedSchoolRepository.deleteAllByUserId(user.getId());
        gradeRepository.deleteAllByUserId(user.getId());
        inquiryRepository.deleteAllByUserId(user.getId());
        photoRepository.deleteAllByUserId(user.getId());
        sessionService.removeAll(user);
        userRepository.deleteById(user.getId());
    }
}
