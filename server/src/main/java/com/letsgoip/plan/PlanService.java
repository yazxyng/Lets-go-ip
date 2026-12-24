package com.letsgoip.plan;

import com.letsgoip.card.Card;
import com.letsgoip.card.CardRepository;
import com.letsgoip.plan.TodayResponse.BundleResponse;
import com.letsgoip.plan.TodayResponse.CardResponse;
import com.letsgoip.progress.BusyDay;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.Completion;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.user.User;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final CardRepository cardRepository;
    private final CompletionRepository completionRepository;
    private final BusyDayRepository busyDayRepository;
    private final Clock clock;
    private final Scheduler scheduler = new Scheduler();

    @Transactional(readOnly = true)
    public TodayResponse getToday(User user, Condition condition) {
        LocalDate today = LocalDate.now(clock);
        Map<Long, Card> cards = cardRepository.findAll().stream()
                .collect(Collectors.toMap(Card::getId, Function.identity()));
        Map<Long, LocalDate> completions = completionRepository.findAllByUserId(user.getId()).stream()
                .collect(Collectors.toMap(completion -> completion.getCard().getId(), Completion::getDoneDate));
        Set<LocalDate> busyDays = busyDayRepository.findAllByUserId(user.getId()).stream()
                .map(BusyDay::getDate)
                .collect(Collectors.toSet());

        Schedule schedule = scheduler.schedule(cards.values().stream().map(this::toScheduleCard).toList(),
                user.getStartDate(), user.getDeadline(), today, completions, busyDays);

        List<BundleResponse> bundles = todayBundles(schedule, today, condition, completions.keySet()).stream()
                .map(bundle -> new BundleResponse(bundle.cardIds().stream()
                        .map(id -> CardResponse.of(cards.get(id), completions.containsKey(id)))
                        .toList()))
                .toList();
        return new TodayResponse(today, status(schedule, bundles, busyDays.contains(today)), schedule.limitRaised(),
                bundles);
    }

    /** 컨디션이 낮으면 한 장만 남긴다. 이미 완료한 카드는 모두 보여준다. 숨긴 카드는 내일 계산에 다시 들어간다. */
    private List<Schedule.Bundle> todayBundles(Schedule schedule, LocalDate today, Condition condition,
                                               Set<Long> completedIds) {
        List<Schedule.Bundle> bundles = schedule.days().stream()
                .filter(day -> day.date().equals(today))
                .flatMap(day -> day.bundles().stream())
                .toList();
        if (condition == Condition.NORMAL) {
            return bundles;
        }
        // Scheduler가 오늘 완료한 카드를 앞에 놓는다.
        long started = bundles.stream()
                .filter(bundle -> bundle.cardIds().stream().anyMatch(completedIds::contains))
                .count();
        return bundles.stream().limit(Math.max(1, started)).toList();
    }

    private TodayStatus status(Schedule schedule, List<BundleResponse> bundles, boolean busyDay) {
        if (schedule.closed()) {
            return TodayStatus.CLOSED;
        }
        if (!bundles.isEmpty()) {
            return TodayStatus.CARDS;
        }
        if (schedule.days().isEmpty()) {
            return TodayStatus.FINISHED;
        }
        return busyDay ? TodayStatus.REST : TodayStatus.EMPTY;
    }

    private ScheduleCard toScheduleCard(Card card) {
        return new ScheduleCard(card.getId(), card.getPriority(), card.getDaysBeforeDeadline(), card.getMergeGroup());
    }
}
