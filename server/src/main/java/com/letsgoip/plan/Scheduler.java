package com.letsgoip.plan;

import com.letsgoip.card.Priority;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 남은 기간에 맞춰 카드를 다시 배치한다.
 *
 * <p>오늘 완료한 카드는 아직 남은 카드처럼 계산에 넣고 오늘 자리에 고정한다.
 * 그래서 오늘 카드를 완료해도 다음 카드가 밀려오지 않는다.
 */
public class Scheduler {

    static final int LIGHT_LIMIT = 1;
    static final int MAX_BUNDLE_SIZE = 3;
    /** 마감 직전의 이 기간은 간격을 넓히지 않는다. 제출 카드가 접수 시작 전으로 당겨지면 안 되기 때문이다. */
    static final int FIXED_DAYS = 7;

    /**
     * @param startDate   사용자가 플래너를 시작한 날
     * @param completions 카드 id별 완료 날짜
     * @param busyDays    쉬는 날
     * @param lightDays   특수 일정에서 최소한만 유지하기로 한 날. 하루 한 장만 놓는다.
     * @param usualLimit  사용자가 고른 하루 최대 장수. 필수 카드가 넘치면 이보다 늘어날 수 있다.
     */
    public Schedule schedule(Collection<ScheduleCard> cards, LocalDate startDate, LocalDate deadline,
                             LocalDate today, Map<Long, LocalDate> completions, Set<LocalDate> busyDays,
                             Set<LocalDate> lightDays, int usualLimit) {
        if (today.isAfter(deadline)) {
            return new Schedule(List.of(), List.of(), usualLimit, false, true);
        }

        List<Unit> units = new ArrayList<>(stretch(cards, startDate, deadline).stream()
                .filter(card -> !completions.containsKey(card.id()) || today.equals(completions.get(card.id())))
                .sorted(Comparator.comparingInt(ScheduleCard::daysBeforeDeadline).reversed()
                        .thenComparingLong(ScheduleCard::id))
                .map(card -> new Unit(List.of(card), completions.containsKey(card.id())))
                .toList());
        Days days = new Days(availableDays(deadline, today, busyDays), lightDays);
        int baseLimit = usualLimit;
        if (lightDays.containsAll(days.dates())) {
            // 남은 날이 모두 한 장인 날이면 필수 카드를 넘길 곳이 없으므로, 한 장에서 시작해 필요한 만큼 늘린다.
            days = new Days(days.dates(), Set.of());
            baseLimit = LIGHT_LIMIT;
        }

        List<Long> folded = new ArrayList<>();
        fold(units, Priority.EXTRA, days, today, baseLimit, folded);
        fold(units, Priority.SHOULD, days, today, baseLimit, folded);
        merge(units, days, today, baseLimit);
        int limit = baseLimit;
        while (!fits(units, days, today, limit)) {
            limit++;
        }

        return new Schedule(place(units, days, deadline, today, limit), List.copyOf(folded), limit,
                limit > baseLimit, false);
    }

    /** 카드가 시작되는 날보다 일찍 시작했으면, 시작한 날부터 카드가 나오도록 간격을 고르게 넓힌다. */
    private List<ScheduleCard> stretch(Collection<ScheduleCard> cards, LocalDate startDate, LocalDate deadline) {
        long total = ChronoUnit.DAYS.between(startDate, deadline);
        int first = cards.stream().mapToInt(ScheduleCard::daysBeforeDeadline).max().orElse(0);
        if (first <= FIXED_DAYS || total <= first) {
            return List.copyOf(cards);
        }
        double ratio = (double) (total - FIXED_DAYS) / (first - FIXED_DAYS);
        return cards.stream()
                .map(card -> card.daysBeforeDeadline() <= FIXED_DAYS ? card : new ScheduleCard(
                        card.id(), card.priority(),
                        FIXED_DAYS + (int) Math.round((card.daysBeforeDeadline() - FIXED_DAYS) * ratio),
                        card.mergeGroup()))
                .toList();
    }

    /** 오늘부터 마감 전날까지 쉬는 날을 뺀 날. 하루도 없으면 마감일 당일을 쓴다. */
    private List<LocalDate> availableDays(LocalDate deadline, LocalDate today, Set<LocalDate> busyDays) {
        List<LocalDate> days = today.datesUntil(deadline).filter(day -> !busyDays.contains(day)).toList();
        return days.isEmpty() ? List.of(deadline) : days;
    }

    /** 오늘 완료한 카드도 자리를 차지한다. 쉬는 날에 완료한 카드는 자리를 쓰지 않는다. */
    private boolean fits(List<Unit> units, Days days, LocalDate today, int limit) {
        long needed = days.dates().contains(today)
                ? units.size()
                : units.stream().filter(unit -> !unit.doneToday()).count();
        return needed <= days.capacity(limit);
    }

    /** 자리가 맞을 때까지 원래 날짜가 이른 카드부터 접는다. */
    private void fold(List<Unit> units, Priority priority, Days days, LocalDate today, int limit,
                      List<Long> folded) {
        for (Unit unit : List.copyOf(units)) {
            if (fits(units, days, today, limit)) {
                return;
            }
            ScheduleCard card = unit.cards().get(0);
            if (card.priority() == priority && !unit.doneToday()) {
                units.remove(unit);
                folded.add(card.id());
            }
        }
    }

    /** 자리가 맞을 때까지 같은 그룹의 필수 카드를 앞에서부터 묶는다. */
    private void merge(List<Unit> units, Days days, LocalDate today, int limit) {
        int i = 0;
        while (i < units.size() && !fits(units, days, today, limit)) {
            int next = findMergeable(units, i);
            if (next < 0) {
                i++;
            } else {
                units.set(i, units.get(i).mergedWith(units.remove(next)));
            }
        }
    }

    private int findMergeable(List<Unit> units, int index) {
        for (int i = index + 1; i < units.size(); i++) {
            if (units.get(index).canMerge(units.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private List<Schedule.Day> place(List<Unit> units, Days days, LocalDate deadline,
                                     LocalDate today, int limit) {
        List<Unit> done = units.stream().filter(Unit::doneToday).toList();
        List<Unit> waiting = units.stream().filter(unit -> !unit.doneToday())
                .sorted(Comparator.comparingInt(Unit::daysBeforeDeadline).reversed())
                .toList();

        // 하루에 limit칸씩 자리를 펼친다. 오늘 완료한 카드가 쓴 칸은 뺀다.
        List<LocalDate> slots = new ArrayList<>();
        for (LocalDate day : days.dates()) {
            int used = day.equals(today) ? done.size() : 0;
            for (int i = used; i < days.capacity(day, limit); i++) {
                slots.add(day);
            }
        }

        Map<LocalDate, List<Schedule.Bundle>> plan = new TreeMap<>();
        done.forEach(unit -> add(plan, today, unit));

        // 순서를 지키며 원래 날짜 이후의 첫 칸에 놓되, 뒤에 남은 카드가 들어갈 칸은 남겨둔다.
        int slot = 0;
        for (int i = 0; i < waiting.size(); i++) {
            Unit unit = waiting.get(i);
            LocalDate idealDay = deadline.minusDays(unit.daysBeforeDeadline());
            int lastSlot = slots.size() - (waiting.size() - i);
            while (slot < lastSlot && slots.get(slot).isBefore(idealDay)) {
                slot++;
            }
            add(plan, slots.get(slot), unit);
            slot++;
        }

        return plan.entrySet().stream()
                .map(entry -> new Schedule.Day(entry.getKey(), List.copyOf(entry.getValue())))
                .toList();
    }

    private void add(Map<LocalDate, List<Schedule.Bundle>> plan, LocalDate day, Unit unit) {
        plan.computeIfAbsent(day, key -> new ArrayList<>())
                .add(new Schedule.Bundle(unit.cards().stream().map(ScheduleCard::id).toList()));
    }

    /** 카드를 놓을 수 있는 날과 그중 한 장만 놓는 날 */
    private record Days(List<LocalDate> dates, Set<LocalDate> lightDays) {

        int capacity(LocalDate day, int limit) {
            return lightDays.contains(day) ? LIGHT_LIMIT : limit;
        }

        long capacity(int limit) {
            return dates.stream().mapToLong(day -> capacity(day, limit)).sum();
        }
    }

    /** 한 칸을 차지하는 카드 또는 카드 묶음. 묶음 안에 오늘 완료한 카드가 있으면 오늘에 고정한다. */
    private record Unit(List<ScheduleCard> cards, boolean doneToday) {

        /** 묶음은 가장 늦은 카드의 날짜를 따른다. 앞 단계 카드보다 먼저 나오지 않게 하기 위해서다. */
        int daysBeforeDeadline() {
            return cards.get(cards.size() - 1).daysBeforeDeadline();
        }

        boolean canMerge(Unit other) {
            ScheduleCard mine = cards.get(0);
            ScheduleCard others = other.cards.get(0);
            return mine.priority() == Priority.MUST && others.priority() == Priority.MUST
                    && mine.mergeGroup() != null && mine.mergeGroup().equals(others.mergeGroup())
                    && cards.size() + other.cards.size() <= MAX_BUNDLE_SIZE;
        }

        Unit mergedWith(Unit other) {
            List<ScheduleCard> merged = new ArrayList<>(cards);
            merged.addAll(other.cards);
            return new Unit(List.copyOf(merged), doneToday || other.doneToday);
        }
    }
}
