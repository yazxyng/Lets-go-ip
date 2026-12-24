package com.letsgoip.global;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** 오늘을 10월 1일로 고정한다. UTC로는 아직 9월 30일이라 한국 시간 기준인지도 함께 확인된다. */
@TestConfiguration
public class FixedClock {

    public static final LocalDate TODAY = LocalDate.of(2026, 10, 1);

    @Bean
    @Primary
    Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-09-30T16:00:00Z"), ZoneId.of("Asia/Seoul"));
    }
}
