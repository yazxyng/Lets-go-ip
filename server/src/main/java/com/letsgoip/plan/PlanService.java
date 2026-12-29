package com.letsgoip.plan;

import com.letsgoip.card.Card;
import com.letsgoip.card.CardRepository;
import com.letsgoip.card.Priority;
import com.letsgoip.card.Track;
import com.letsgoip.plan.PlanResponse.DayResponse;
import com.letsgoip.plan.SummaryResponse.Preparation;
import com.letsgoip.progress.BusyDay;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.Completion;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.special.SpecialPeriod;
import com.letsgoip.special.SpecialPeriodRepository;
import com.letsgoip.user.User;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanService {

    static final int MAX_STARS = 5;

    private final CardRepository cardRepository;
    private final CompletionRepository completionRepository;
    private final BusyDayRepository busyDayRepository;
    private final SpecialPeriodRepository periodRepository;
    private final Clock clock;
    private final Scheduler scheduler = new Scheduler();

    public TodayResponse getToday(User user, Condition condition) {
        Plan plan = calculate(user);
        List<BundleResponse> bundles = plan.toResponses(todayBundles(plan, condition));
        return new TodayResponse(plan.today(), status(plan, bundles), plan.schedule().limitRaised(), bundles);
    }

    public PlanResponse getAll(User user) {
        Plan plan = calculate(user);
        Schedule schedule = plan.schedule();
        List<DayResponse> days = Stream.concat(
                        pastDays(plan),
                        schedule.days().stream().map(day -> new DayResponse(day.date(), plan.toResponses(day.bundles()))))
                .toList();
        return new PlanResponse(plan.today(), user.getStartDate(), user.getDeadline(), schedule.closed(),
                schedule.limitRaised(), days, busyDays(plan, user),
                schedule.foldedCardIds().stream().map(plan::toResponse).toList());
    }

    /** 면접 카드는 면접 준비로, 나머지(전형 파악, 자소서, 포트폴리오)는 원서 준비로 센다. */
    public SummaryResponse getSummary(User user) {
        Plan plan = calculate(user);
        return new SummaryResponse(plan.today(), user.getDeadline(), stars(plan),
                specialPeriod(plan),
                preparation(plan, track -> track != Track.INTERVIEW),
                preparation(plan, track -> track == Track.INTERVIEW));
    }

    private String specialPeriod(Plan plan) {
        return plan.periods().stream()
                .filter(period -> period.contains(plan.today()))
                .map(SpecialPeriod::getName)
                .findFirst().orElse(null);
    }

    /** 접히지 않는 필수 카드로만 센다. 일정을 다시 짜거나 하루 카드 수를 바꿔도 별이 줄지 않는다. */
    private int stars(Plan plan) {
        List<Long> must = plan.cards().values().stream()
                .filter(card -> card.getPriority() == Priority.MUST)
                .map(Card::getId)
                .toList();
        long done = must.stream().filter(plan.completions()::containsKey).count();
        return 1 + (int) ((MAX_STARS - 1) * done / must.size());
    }

    private Preparation preparation(Plan plan, Predicate<Track> tracks) {
        int doneCount = (int) plan.completions().keySet().stream()
                .filter(id -> tracks.test(plan.cards().get(id).getTrack()))
                .count();
        List<Long> waiting = plan.schedule().days().stream()
                .flatMap(day -> day.bundles().stream())
                .flatMap(bundle -> bundle.cardIds().stream())
                .filter(id -> !plan.completions().containsKey(id) && tracks.test(plan.cards().get(id).getTrack()))
                .toList();
        return new Preparation(doneCount, doneCount + waiting.size(),
                waiting.isEmpty() ? null : plan.toResponse(waiting.get(0)));
    }

    /** 마감일을 앞당기면 마감 뒤에 남는 쉬는 날은 보여주지 않는다. */
    private List<LocalDate> busyDays(Plan plan, User user) {
        return plan.busyDays().stream().filter(date -> !date.isAfter(user.getDeadline())).sorted().toList();
    }

    private Plan calculate(User user) {
        LocalDate today = LocalDate.now(clock);
        Map<Long, Card> cards = cardRepository.findAll().stream()
                .collect(Collectors.toMap(Card::getId, Function.identity()));
        Map<Long, LocalDate> completions = completionRepository.findAllByUserId(user.getId()).stream()
                .collect(Collectors.toMap(completion -> completion.getCard().getId(), Completion::getDoneDate));
        List<SpecialPeriod> periods = periodRepository.findAllByUserIdOrderByStartDateAscIdAsc(user.getId());
        Set<LocalDate> busyDays = Stream.concat(
                        busyDayRepository.findAllByUserId(user.getId()).stream().map(BusyDay::getDate),
                        dates(periods, SpecialPeriod::isRest))
                .collect(Collectors.toSet());
        Set<LocalDate> lightDays = dates(periods, period -> !period.isRest()).collect(Collectors.toSet());
        Schedule schedule = scheduler.schedule(cards.values().stream().map(this::toScheduleCard).toList(),
                user.getStartDate(), user.getDeadline(), today, completions, busyDays,
                lightDays, user.getDailyCards());
        return new Plan(today, cards, completions, busyDays, periods, schedule);
    }

    private Stream<LocalDate> dates(List<SpecialPeriod> periods, Predicate<SpecialPeriod> condition) {
        return periods.stream().filter(condition).flatMap(SpecialPeriod::dates);
    }

    /** 컨디션이 낮으면 한 장만 남긴다. 이미 완료한 카드는 모두 보여준다. 숨긴 카드는 내일 계산에 다시 들어간다. */
    private List<Schedule.Bundle> todayBundles(Plan plan, Condition condition) {
        List<Schedule.Bundle> bundles = plan.schedule().days().stream()
                .filter(day -> day.date().equals(plan.today()))
                .flatMap(day -> day.bundles().stream())
                .toList();
        if (condition == Condition.NORMAL) {
            return bundles;
        }
        // Scheduler가 오늘 완료한 카드를 앞에 놓는다.
        long started = bundles.stream()
                .filter(bundle -> bundle.cardIds().stream().anyMatch(plan.completions()::containsKey))
                .count();
        return bundles.stream().limit(Math.max(1, started)).toList();
    }

    private TodayStatus status(Plan plan, List<BundleResponse> bundles) {
        if (plan.schedule().closed()) {
            return TodayStatus.CLOSED;
        }
        if (!bundles.isEmpty()) {
            return TodayStatus.CARDS;
        }
        if (plan.schedule().days().isEmpty()) {
            return TodayStatus.FINISHED;
        }
        return plan.busyDays().contains(plan.today()) ? TodayStatus.REST : TodayStatus.EMPTY;
    }

    /** 완료한 날짜별로 모은다. 오늘 완료한 카드는 일정에 이미 있으므로, 일정이 없는 마감 뒤에만 넣는다. */
    private Stream<DayResponse> pastDays(Plan plan) {
        Map<LocalDate, List<BundleResponse>> days = new TreeMap<>();
        plan.completions().entrySet().stream()
                .filter(entry -> entry.getValue().isBefore(plan.today()) || plan.schedule().closed())
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> days.computeIfAbsent(entry.getValue(), date -> new ArrayList<>())
                        .add(new BundleResponse(List.of(plan.toResponse(entry.getKey())))));
        return days.entrySet().stream().map(entry -> new DayResponse(entry.getKey(), entry.getValue()));
    }

    private ScheduleCard toScheduleCard(Card card) {
        return new ScheduleCard(card.getId(), card.getPriority(), card.getDaysBeforeDeadline(), card.getMergeGroup());
    }

    private record Plan(LocalDate today, Map<Long, Card> cards, Map<Long, LocalDate> completions,
                        Set<LocalDate> busyDays, List<SpecialPeriod> periods, Schedule schedule) {

        List<BundleResponse> toResponses(List<Schedule.Bundle> bundles) {
            return bundles.stream()
                    .map(bundle -> new BundleResponse(bundle.cardIds().stream().map(this::toResponse).toList()))
                    .toList();
        }

        CardResponse toResponse(Long cardId) {
            return CardResponse.of(cards.get(cardId), completions.containsKey(cardId));
        }
    }
}
