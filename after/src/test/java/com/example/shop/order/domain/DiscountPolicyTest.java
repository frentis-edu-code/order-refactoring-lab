package com.example.shop.order.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

/** 시계를 고정해서 날짜에 따라 달라지는 규칙(회원의 날)까지 날짜와 상관없이 확인한다. */
class DiscountPolicyTest {

    private static Clock clockOn(String date) {
        return Clock.fixed(Instant.parse(date + "T03:00:00Z"), ZoneId.of("UTC"));
    }

    private final DiscountPolicy onNormalDay = new DiscountPolicy(clockOn("2026-12-15"));
    private final DiscountPolicy onFirstDay = new DiscountPolicy(clockOn("2026-12-01"));

    @Test
    void 등급별_할인율을_곱하고_원_미만을_버린다() {
        assertEquals(1234, onNormalDay.calculate(12_345, Grade.VIP, null, false));
        assertEquals(617, onNormalDay.calculate(12_345, Grade.GOLD, null, false));
        assertEquals(246, onNormalDay.calculate(12_345, Grade.SILVER, null, false));
        assertEquals(0, onNormalDay.calculate(12_345, Grade.BASIC, null, false));
    }

    @Test
    void 모르는_등급은_할인이_없다() {
        assertEquals(Grade.BASIC, Grade.from("PLATINUM"));
    }

    @Test
    void 대량_구매_할인은_99999원에는_없고_100001원에는_있다() {
        assertEquals(0, onNormalDay.calculate(99_999, Grade.BASIC, null, false));
        assertEquals(5_000, onNormalDay.calculate(100_001, Grade.BASIC, null, false));
    }

    @Test
    void 회원의_날은_1일에만_1퍼센트가_추가되고_다른_날에는_없다() {
        assertEquals(201, onFirstDay.calculate(20_199, Grade.BASIC, null, false));
        assertEquals(0, onNormalDay.calculate(20_199, Grade.BASIC, null, false));
    }

    @Test
    void 첫_주문이고_30000원_이상일_때만_쿠폰이_적용된다() {
        assertEquals(10_000, onNormalDay.calculate(50_000, Grade.BASIC, "WELCOME", true));
        assertEquals(0, onNormalDay.calculate(29_999, Grade.BASIC, "WELCOME", true));
        assertEquals(0, onNormalDay.calculate(50_000, Grade.BASIC, "WELCOME", false));
    }

    @Test
    void 할인_합계는_주문_금액의_30퍼센트를_넘지_않는다() {
        // 등급 3,000 + 쿠폰 10,000 = 13,000 > 9,000
        assertEquals(9_000, onNormalDay.calculate(30_000, Grade.VIP, "WELCOME", true));
        assertEquals(9_000, onNormalDay.calculate(30_001, Grade.BASIC, "WELCOME", true));
    }

    @Test
    void 회원의_날까지_더해도_상한을_넘지_않는다() {
        assertEquals(12_000, onFirstDay.calculate(40_000, Grade.GOLD, "WELCOME", true));
    }
}
