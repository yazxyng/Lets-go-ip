package com.letsgoip.progress;

import com.letsgoip.card.Card;
import com.letsgoip.card.CardRepository;
import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 같은 요청이 여러 번 와도 결과가 같다. */
@Service
@RequiredArgsConstructor
public class ProgressService {

    private final CardRepository cardRepository;
    private final CompletionRepository completionRepository;
    private final BusyDayRepository busyDayRepository;
    private final Clock clock;

    /** 이미 완료한 카드는 처음 완료한 날짜를 유지한다. */
    public void complete(User user, Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "카드를 찾지 못했어요."));
        if (!completionRepository.existsByUserIdAndCardId(user.getId(), cardId)) {
            saveOnce(completionRepository, new Completion(user, card, LocalDate.now(clock)));
        }
    }

    @Transactional
    public void cancelCompletion(User user, Long cardId) {
        completionRepository.deleteByUserIdAndCardId(user.getId(), cardId);
    }

    public void addBusyDay(User user, LocalDate date) {
        if (date.isBefore(LocalDate.now(clock)) || date.isAfter(user.getDeadline())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "쉬는 날은 오늘부터 마감일 사이에서 골라주세요.");
        }
        if (!busyDayRepository.existsByUserIdAndDate(user.getId(), date)) {
            saveOnce(busyDayRepository, new BusyDay(user, date));
        }
    }

    @Transactional
    public void removeBusyDay(User user, LocalDate date) {
        busyDayRepository.deleteByUserIdAndDate(user.getId(), date);
    }

    /** 버튼을 연달아 눌러 같은 요청이 동시에 오면, 먼저 저장된 것을 그대로 둔다. */
    private <T> void saveOnce(JpaRepository<T, Long> repository, T entity) {
        try {
            repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            // 이미 저장됨
        }
    }
}
