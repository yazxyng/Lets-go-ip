package com.letsgoip.plan;

import static com.letsgoip.card.Priority.EXTRA;
import static com.letsgoip.card.Priority.MUST;
import static com.letsgoip.card.Priority.SHOULD;
import static org.assertj.core.api.Assertions.assertThat;

import com.letsgoip.card.Priority;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class SchedulerTest {

    static final LocalDate DEADLINE = LocalDate.of(2026, 10, 31);

    final Scheduler scheduler = new Scheduler();

    // 여유 있음

    @Test
    void 여유가_있으면_원래_날짜에_놓는다() {
        Schedule schedule = schedule(dDay(10), card(1, MUST, 5), card(2, EXTRA, 3));

        assertThat(schedule.days()).containsExactly(day(5, 1), day(3, 2));
        assertThat(schedule.foldedCardIds()).isEmpty();
        assertThat(schedule.limitRaised()).isFalse();
    }

    @Test
    void 하루에_두_장까지만_놓고_나머지는_다음_날로_보낸다() {
        Schedule schedule = schedule(dDay(10), card(1, MUST, 5), card(2, MUST, 5), card(3, MUST, 5));

        assertThat(schedule.days()).containsExactly(day(5, 1, 2), day(4, 3));
    }

    @Test
    void 뒤가_가득_차면_앞으로_당긴다() {
        Schedule schedule = schedule(dDay(3), card(1, MUST, 1), card(2, MUST, 1), card(3, MUST, 1));

        assertThat(schedule.days()).containsExactly(day(2, 1), day(1, 2, 3));
    }

    // 늦게 시작

    @Test
    void 지난_카드는_오늘부터_순서대로_놓는다() {
        Schedule schedule = schedule(dDay(2), card(1, MUST, 9), card(2, SHOULD, 8), card(3, MUST, 7));

        assertThat(schedule.days()).containsExactly(day(2, 1, 2), day(1, 3));
    }

    @Test
    void 넘치면_여유_카드를_권장_카드보다_먼저_접는다() {
        Schedule schedule = schedule(dDay(1), card(1, SHOULD, 9), card(2, MUST, 8), card(3, EXTRA, 7));

        assertThat(schedule.foldedCardIds()).containsExactly(3L);
        assertThat(schedule.days()).containsExactly(day(1, 1, 2));
    }

    @Test
    void 필요한_만큼만_접는다() {
        Schedule schedule = schedule(dDay(1), card(1, EXTRA, 9), card(2, EXTRA, 8), card(3, EXTRA, 7));

        assertThat(schedule.foldedCardIds()).containsExactly(1L);
    }

    @Test
    void 접어도_넘치면_같은_그룹의_필수_카드를_세_개까지_묶는다() {
        Schedule schedule = schedule(dDay(1), must(1, 9, "a"), must(2, 8, "a"), must(3, 7, "a"), must(4, 6, "a"),
                card(5, SHOULD, 5));

        assertThat(schedule.foldedCardIds()).containsExactly(5L);
        assertThat(schedule.days()).containsExactly(new Schedule.Day(dDay(1), List.of(bundle(1, 2, 3), bundle(4))));
        assertThat(schedule.limitRaised()).isFalse();
    }

    @Test
    void 묶어도_넘치면_하루_장수를_늘리고_표시한다() {
        Schedule schedule = schedule(dDay(1), card(1, MUST, 9), must(2, 8, "a"), must(3, 7, "b"));

        assertThat(schedule.days()).containsExactly(day(1, 1, 2, 3));
        assertThat(schedule.dailyLimit()).isEqualTo(3);
        assertThat(schedule.limitRaised()).isTrue();
    }

    // 쉬는 날

    @Test
    void 쉬는_날에는_놓지_않는다() {
        Schedule schedule = plan(List.of(card(1, MUST, 5)), dDay(10), DEADLINE, dDay(10), Map.of(),
                Set.of(dDay(5)));

        assertThat(schedule.days()).containsExactly(day(4, 1));
    }

    @Test
    void 남은_날이_모두_쉬는_날이면_마감일에_놓는다() {
        Schedule schedule = plan(List.of(card(1, MUST, 5)), dDay(2), DEADLINE, dDay(2), Map.of(),
                Set.of(dDay(2), dDay(1)));

        assertThat(schedule.days()).containsExactly(day(0, 1));
    }

    // 완료

    @Test
    void 어제까지_완료한_카드는_빠진다() {
        Schedule schedule = plan(List.of(card(1, MUST, 5), card(2, MUST, 5)), dDay(5), DEADLINE, dDay(5),
                Map.of(1L, dDay(6)), Set.of());

        assertThat(schedule.days()).containsExactly(day(5, 2));
    }

    @Test
    void 오늘_카드를_완료해도_다음_카드가_밀려오지_않는다() {
        Schedule schedule = plan(
                List.of(card(1, MUST, 9), card(2, MUST, 8), card(3, MUST, 7)), dDay(5), DEADLINE, dDay(5),
                Map.of(1L, dDay(5), 2L, dDay(5)), Set.of());

        assertThat(schedule.days()).containsExactly(day(5, 1, 2), day(4, 3));
    }

    @Test
    void 늘어난_하루_장수는_오늘_카드를_모두_완료해도_그대로다() {
        List<ScheduleCard> cards = List.of(card(1, MUST, 9), card(2, MUST, 8), card(3, MUST, 7), card(4, MUST, 6),
                card(5, MUST, 5));

        Schedule schedule = plan(cards, dDay(2), DEADLINE, dDay(2),
                Map.of(1L, dDay(2), 2L, dDay(2), 3L, dDay(2)), Set.of());

        assertThat(schedule.dailyLimit()).isEqualTo(3);
        assertThat(schedule.days()).containsExactly(day(2, 1, 2, 3), day(1, 4, 5));
    }

    @Test
    void 쉬는_날에_완료해도_오늘에_들어간다() {
        Schedule schedule = plan(List.of(card(1, MUST, 5), card(2, MUST, 5)), dDay(5), DEADLINE, dDay(5),
                Map.of(1L, dDay(5)), Set.of(dDay(5)));

        assertThat(schedule.days()).containsExactly(day(5, 1), day(4, 2));
    }

    // 특수 일정에 한 장만

    @Test
    void 한_장인_날에는_한_장만_놓고_나머지는_다음_날로_보낸다() {
        Schedule schedule = withLightDays(Set.of(dDay(5), dDay(4)), dDay(10),
                card(1, MUST, 5), card(2, MUST, 5), card(3, MUST, 5), card(4, MUST, 5));

        assertThat(schedule.days()).containsExactly(day(5, 1), day(4, 2), day(3, 3, 4));
        assertThat(schedule.limitRaised()).isFalse();
    }

    @Test
    void 필수_카드가_넘치면_한_장인_날은_두고_다른_날을_늘린다() {
        Schedule schedule = withLightDays(Set.of(dDay(2)), dDay(2),
                card(1, MUST, 9), card(2, MUST, 8), card(3, MUST, 7), card(4, MUST, 6));

        assertThat(schedule.days()).containsExactly(day(2, 1), day(1, 2, 3, 4));
        assertThat(schedule.limitRaised()).isTrue();
    }

    @Test
    void 남은_날이_모두_한_장인_날이면_필요한_만큼만_늘린다() {
        Schedule schedule = withLightDays(Set.of(dDay(1)), dDay(1), card(1, MUST, 9), card(2, MUST, 8));

        assertThat(schedule.days()).containsExactly(day(1, 1, 2));
        assertThat(schedule.limitRaised()).isTrue();
    }

    // 하루 한 장

    @Test
    void 하루_한_장을_고르면_한_장씩_놓는다() {
        Schedule schedule = onePerDay(dDay(10), card(1, MUST, 5), card(2, MUST, 5));

        assertThat(schedule.days()).containsExactly(day(5, 1), day(4, 2));
        assertThat(schedule.limitRaised()).isFalse();
    }

    @Test
    void 하루_한_장이어도_필수_카드가_넘치면_장수를_늘리고_표시한다() {
        Schedule schedule = onePerDay(dDay(1), card(1, MUST, 9), card(2, MUST, 8), card(3, EXTRA, 7));

        assertThat(schedule.foldedCardIds()).containsExactly(3L);
        assertThat(schedule.days()).containsExactly(day(1, 1, 2));
        assertThat(schedule.limitRaised()).isTrue();
    }

    // 마감

    @Test
    void 마감일_당일에는_남은_카드를_오늘_보여준다() {
        assertThat(schedule(DEADLINE, card(1, MUST, 1)).days()).containsExactly(day(0, 1));
    }

    @Test
    void 마감이_지나면_카드_없이_마감_표시만_준다() {
        Schedule schedule = schedule(DEADLINE.plusDays(1), card(1, MUST, 1));

        assertThat(schedule.closed()).isTrue();
        assertThat(schedule.days()).isEmpty();
    }

    // 실제 카드 41장

    @Test
    void 실제_카드는_30일_전에_시작하면_모두_원래_날짜에_놓인다() throws Exception {
        List<ScheduleCard> cards = realCards();
        Schedule schedule = plan(cards, dDay(30), DEADLINE, dDay(30), Map.of(), Set.of());

        assertThat(schedule.foldedCardIds()).isEmpty();
        Map<Long, LocalDate> dates = new HashMap<>();
        schedule.days().forEach(day -> day.bundles().forEach(b -> b.cardIds().forEach(id -> dates.put(id, day.date()))));
        assertThat(cards).allSatisfy(
                card -> assertThat(dates.get(card.id())).isEqualTo(dDay(card.daysBeforeDeadline())));
    }

    @Test
    void 일찍_시작하면_첫날부터_카드가_나오고_간격이_넓어진다() throws Exception {
        for (int total : List.of(31, 45, 60, 120, 200)) {
            Schedule schedule = plan(realCards(), dDay(total), DEADLINE, dDay(total), Map.of(), Set.of());

            assertThat(schedule.foldedCardIds()).isEmpty();
            assertThat(schedule.days().get(0)).isEqualTo(day(total, 1, 2));
            // 카드가 없는 날이 몰리지 않는다.
            for (int i = 1; i < schedule.days().size(); i++) {
                long gap = ChronoUnit.DAYS.between(schedule.days().get(i - 1).date(), schedule.days().get(i).date());
                assertThat(gap).isLessThanOrEqualTo(2L * total / 30 + 2);
            }
        }
    }

    @Test
    void 일찍_시작해도_마지막_7일의_카드는_원래_날짜에_놓는다() {
        Schedule schedule = plan(List.of(card(1, MUST, 30), card(2, MUST, 7), card(3, MUST, 2)),
                dDay(60), DEADLINE, dDay(60), Map.of(), Set.of());

        assertThat(schedule.days()).containsExactly(day(60, 1), day(7, 2), day(2, 3));
    }

    @Test
    void 일찍_시작한_일정은_날이_지나도_그대로다() {
        List<ScheduleCard> cards = List.of(card(1, MUST, 30), card(2, MUST, 20), card(3, MUST, 10));

        List<Schedule.Day> firstDay = plan(cards, dDay(60), DEADLINE, dDay(60), Map.of(), Set.of()).days();
        List<Schedule.Day> later = plan(cards, dDay(60), DEADLINE, dDay(50), Map.of(1L, dDay(60)),
                Set.of()).days();

        assertThat(later).isEqualTo(firstDay.subList(1, 3));
    }

    @Test
    void 실제_카드는_5일_전에_시작해도_하루_두_장이고_4일_전부터_늘어난다() throws Exception {
        assertThat(plan(realCards(), dDay(5), DEADLINE, dDay(5), Map.of(), Set.of()).limitRaised()).isFalse();
        assertThat(plan(realCards(), dDay(4), DEADLINE, dDay(4), Map.of(), Set.of()).limitRaised()).isTrue();
    }

    @Test
    void 어떤_상황에서도_규칙을_지킨다() throws Exception {
        List<ScheduleCard> cards = realCards();
        Random random = new Random(1);
        for (int round = 0; round < 5000; round++) {
            LocalDate today = dDay(random.nextInt(91));
            LocalDate startDate = today.minusDays(random.nextInt(60));
            Map<Long, LocalDate> completions = new HashMap<>();
            cards.stream().filter(card -> random.nextInt(4) == 0)
                    .forEach(card -> completions.put(card.id(), today.minusDays(1)));
            Set<LocalDate> busyDays = new HashSet<>();
            int limit = 1 + round % 5;
            today.datesUntil(DEADLINE.plusDays(1)).filter(day -> random.nextInt(4) == 0).forEach(busyDays::add);

            Set<LocalDate> lightDays = new HashSet<>();
            int lightRate = random.nextInt(5);
            today.datesUntil(DEADLINE.plusDays(1)).filter(day -> random.nextInt(4) < lightRate).forEach(lightDays::add);

            Schedule before = scheduler.schedule(cards, startDate, DEADLINE, today, completions, busyDays, lightDays, limit);
            assertFollowsRules(before, cards, completions, busyDays);
            // 다른 날로 넘길 수 있으면 한 장인 날은 꼭 지킨다.
            boolean hasUsualDay = today.datesUntil(DEADLINE)
                    .anyMatch(day -> !busyDays.contains(day) && !lightDays.contains(day));
            assertThat(before.days()).filteredOn(day -> hasUsualDay && lightDays.contains(day.date()))
                    .allSatisfy(day -> assertThat(day.bundles()).hasSize(1));

            // 오늘 카드를 하나씩 완료해도 일정 전체가 그대로다.
            List<Long> todayCards = new ArrayList<>(before.days().stream().filter(day -> day.date().equals(today))
                    .flatMap(day -> day.bundles().stream()).flatMap(b -> b.cardIds().stream()).toList());
            Collections.shuffle(todayCards, random);
            for (Long id : todayCards) {
                completions.put(id, today);
                Schedule after = scheduler.schedule(cards, startDate, DEADLINE, today, completions, busyDays, lightDays, limit);
                assertThat(after.foldedCardIds()).isEqualTo(before.foldedCardIds());
                assertThat(after.dailyLimit()).isEqualTo(before.dailyLimit());
                assertThat(after.days()).hasSameSizeAs(before.days());
                for (int i = 0; i < after.days().size(); i++) {
                    assertThat(after.days().get(i).date()).isEqualTo(before.days().get(i).date());
                    assertThat(after.days().get(i).bundles())
                            .containsExactlyInAnyOrderElementsOf(before.days().get(i).bundles());
                }
            }
        }
    }

    private void assertFollowsRules(Schedule schedule, List<ScheduleCard> cards, Map<Long, LocalDate> completions,
                                    Set<LocalDate> busyDays) {
        List<Long> placed = new ArrayList<>();
        for (Schedule.Day day : schedule.days()) {
            assertThat(day.bundles().size()).isBetween(1, schedule.dailyLimit());
            assertThat(day.date().equals(DEADLINE) || !busyDays.contains(day.date())).isTrue();
            for (Schedule.Bundle bundle : day.bundles()) {
                assertThat(bundle.cardIds().size()).isBetween(1, 3);
                placed.addAll(bundle.cardIds());
            }
        }
        List<Long> all = new ArrayList<>(placed);
        all.addAll(schedule.foldedCardIds());
        assertThat(all).containsExactlyInAnyOrderElementsOf(
                cards.stream().map(ScheduleCard::id).filter(id -> !completions.containsKey(id)).toList());
        assertThat(cards).filteredOn(card -> schedule.foldedCardIds().contains(card.id()))
                .noneMatch(card -> card.priority() == MUST);
    }

    private Schedule schedule(LocalDate today, ScheduleCard... cards) {
        return plan(List.of(cards), today, DEADLINE, today, Map.of(), Set.of());
    }

    /** 평소처럼 하루 두 장 */
    private Schedule plan(List<ScheduleCard> cards, LocalDate startDate, LocalDate deadline, LocalDate today,
                          Map<Long, LocalDate> completions, Set<LocalDate> busyDays) {
        return scheduler.schedule(cards, startDate, deadline, today, completions, busyDays, Set.of(), 2);
    }

    private Schedule withLightDays(Set<LocalDate> lightDays, LocalDate today, ScheduleCard... cards) {
        return scheduler.schedule(List.of(cards), today, DEADLINE, today, Map.of(), Set.of(), lightDays, 2);
    }

    private Schedule onePerDay(LocalDate today, ScheduleCard... cards) {
        return scheduler.schedule(List.of(cards), today, DEADLINE, today, Map.of(), Set.of(), Set.of(), 1);
    }

    private static LocalDate dDay(int days) {
        return DEADLINE.minusDays(days);
    }

    private static ScheduleCard card(long id, Priority priority, int daysBefore) {
        return new ScheduleCard(id, priority, daysBefore, null);
    }

    private static ScheduleCard must(long id, int daysBefore, String group) {
        return new ScheduleCard(id, MUST, daysBefore, group);
    }

    private static Schedule.Bundle bundle(long... ids) {
        return new Schedule.Bundle(Arrays.stream(ids).boxed().toList());
    }

    /** 묶이지 않은 카드만 있는 날 */
    private static Schedule.Day day(int daysBefore, long... ids) {
        return new Schedule.Day(dDay(daysBefore),
                Arrays.stream(ids).mapToObj(id -> bundle(id)).toList());
    }

    private static List<ScheduleCard> realCards() throws Exception {
        try (InputStream file = SchedulerTest.class.getResourceAsStream("/data/cards.json")) {
            List<ScheduleCard> cards = new ArrayList<>();
            for (JsonNode node : new JsonMapper().readTree(file)) {
                JsonNode group = node.get("mergeGroup");
                cards.add(new ScheduleCard(node.get("id").asLong(), Priority.valueOf(node.get("priority").asString()),
                        node.get("dDay").asInt(), group.isNull() ? null : group.asString()));
            }
            return cards;
        }
    }
}
