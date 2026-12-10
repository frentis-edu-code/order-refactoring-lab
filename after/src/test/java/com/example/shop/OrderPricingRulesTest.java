package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** docs/rules.md의 주문 금액부터 결제 금액까지 규칙. 기대값은 코드가 아니라 규칙 문서에서 가져왔다. */
class OrderPricingRulesTest extends ApiTestSupport {

    // 주문 금액
    @Test
    void 주문_금액은_품목별_단가_곱하기_수량의_합이다() throws Exception {
        long pen = product(1_200, 100);
        long note = product(5_500, 100);

        var result = place(BASIC_WITH_HISTORY, null, "SEOUL", line(pen, 3), line(note, 2)).andExpect(status().isCreated());

        int subtotal = 1_200 * 3 + 5_500 * 2;
        expectPricing(result, subtotal, memberDayDiscount(subtotal), 3_000);
    }

    // 등급 할인
    @ParameterizedTest(name = "회원 {0}, 주문 금액 {1}원이면 등급 할인 {2}원")
    @CsvSource({
            "1, 20000, 2000",   // VIP 10%
            "2, 20000, 1000",   // GOLD 5%
            "3, 20000, 400",    // SILVER 2%
            "4, 20000, 0",      // 그 외 0%
            "1, 12345, 1234",   // 원 미만 버림 (1234.5)
            "2, 12345, 617",    // 원 미만 버림 (617.25)
            "3, 12345, 246",    // 원 미만 버림 (246.9)
    })
    void 등급_할인은_주문_금액에_비율을_곱하고_원_미만을_버린다(long customerId, int subtotal, int gradeDiscount) throws Exception {
        var result = place(customerId, null, "SEOUL", itemWorth(subtotal)).andExpect(status().isCreated());

        int discount = gradeDiscount + memberDayDiscount(subtotal);
        expectPricing(result, subtotal, discount, 3_000);
    }

    // 대량 구매 할인
    @Test
    void 주문_금액이_99999원이면_대량_구매_할인이_없다() throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(99_999)).andExpect(status().isCreated());

        expectPricing(result, 99_999, memberDayDiscount(99_999), 0);
    }

    @Test
    void 주문_금액이_100000원이면_대량_구매_할인_5000원이_적용된다() throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(100_000)).andExpect(status().isCreated());

        expectPricing(result, 100_000, 5_000 + memberDayDiscount(100_000), 0);
    }

    @Test
    void 주문_금액이_100001원이면_대량_구매_할인_5000원이_적용된다() throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(100_001)).andExpect(status().isCreated());

        expectPricing(result, 100_001, 5_000 + memberDayDiscount(100_001), 0);
    }

    @Test
    void 대량_구매_할인은_등급_할인과_함께_적용된다() throws Exception {
        var result = place(VIP, null, "SEOUL", itemWorth(200_000)).andExpect(status().isCreated());

        expectPricing(result, 200_000, 20_000 + 5_000 + memberDayDiscount(200_000), 0);
    }

    // 회원의 날
    @Test
    void 회원의_날은_매월_1일에만_1퍼센트를_추가_할인한다() throws Exception {
        int subtotal = 20_199;

        var result = place(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(subtotal)).andExpect(status().isCreated());

        boolean firstDay = LocalDate.now().getDayOfMonth() == 1;
        expectPricing(result, subtotal, firstDay ? 201 : 0, 3_000);
    }

    // 쿠폰
    @Test
    void 첫_주문이고_30000원_이상이면_WELCOME_쿠폰으로_10000원_할인된다() throws Exception {
        var result = place(NEWCOMER, "WELCOME", "SEOUL", itemWorth(50_000)).andExpect(status().isCreated());

        expectPricing(result, 50_000, 10_000 + memberDayDiscount(50_000), 3_000);
    }

    @Test
    void 주문_금액이_29999원이면_쿠폰은_적용되지_않지만_주문은_진행된다() throws Exception {
        var result = place(NEWCOMER, "WELCOME", "SEOUL", itemWorth(29_999)).andExpect(status().isCreated());

        expectPricing(result, 29_999, memberDayDiscount(29_999), 3_000);
    }

    @Test
    void 주문_금액이_30000원이면_쿠폰이_적용된다() throws Exception {
        // 쿠폰 10,000원은 할인 상한 9,000원에 걸리므로 할인은 9,000원이다
        var result = place(NEWCOMER, "WELCOME", "SEOUL", itemWorth(30_000)).andExpect(status().isCreated());

        expectPricing(result, 30_000, 9_000, 3_000);
    }

    @Test
    void 이전_주문이_있으면_쿠폰은_적용되지_않지만_주문은_진행된다() throws Exception {
        var result = place(BASIC_WITH_HISTORY, "WELCOME", "SEOUL", itemWorth(50_000)).andExpect(status().isCreated());

        expectPricing(result, 50_000, memberDayDiscount(50_000));
    }

    @Test
    void 쿠폰은_첫_주문에만_적용된다() throws Exception {
        var first = place(NEWCOMER, "WELCOME", "SEOUL", itemWorth(50_000)).andExpect(status().isCreated());
        var second = place(NEWCOMER, "WELCOME", "SEOUL", itemWorth(50_000)).andExpect(status().isCreated());

        expectPricing(first, 50_000, 10_000 + memberDayDiscount(50_000), 3_000);
        expectPricing(second, 50_000, memberDayDiscount(50_000));
    }

    @Test
    void 없는_쿠폰_코드는_400이고_주문은_저장되지_않는다() throws Exception {
        int before = orderCount();

        place(NEWCOMER, "NO-SUCH-COUPON", "SEOUL", itemWorth(50_000)).andExpect(status().isBadRequest());

        assertEquals(before, orderCount());
    }

    @Test
    void 쿠폰_코드가_비어_있으면_쿠폰_없이_주문한다() throws Exception {
        var result = place(NEWCOMER, "", "SEOUL", itemWorth(50_000)).andExpect(status().isCreated());

        expectPricing(result, 50_000, memberDayDiscount(50_000));
    }

    // 할인 상한
    @Test
    void VIP가_쿠폰까지_쓰면_할인은_주문_금액의_30퍼센트로_제한된다() throws Exception {
        // 등급 3,000 + 쿠폰 10,000 = 13,000원이지만 30%인 9,000원까지만 할인
        var result = place(VIP, "WELCOME", "SEOUL", itemWorth(30_000)).andExpect(status().isCreated());

        expectPricing(result, 30_000, 9_000, 3_000);
    }

    @Test
    void GOLD가_쿠폰을_쓰면_40000원_주문의_할인은_12000원으로_제한된다() throws Exception {
        // 등급 2,000 + 쿠폰 10,000 = 12,000원. 회원의 날이어도 상한 12,000원
        var result = place(GOLD, "WELCOME", "SEOUL", itemWorth(40_000)).andExpect(status().isCreated());

        expectPricing(result, 40_000, 12_000, 3_000);
    }

    @Test
    void 할인_상한은_원_미만을_버린다() throws Exception {
        // 30,001원의 30%는 9,000.3원
        var result = place(NEWCOMER, "WELCOME", "SEOUL", itemWorth(30_001)).andExpect(status().isCreated());

        expectPricing(result, 30_001, 9_000, 3_000);
    }

    @Test
    void 상한에_걸리지_않으면_할인_합계가_그대로_적용된다() throws Exception {
        var result = place(VIP, null, "SEOUL", itemWorth(20_000)).andExpect(status().isCreated());

        expectPricing(result, 20_000, 2_000 + memberDayDiscount(20_000), 3_000);
    }

    // 배송비
    @ParameterizedTest(name = "주문 금액 {0}원의 기본 배송비는 할인 후 금액 기준")
    @CsvSource({"10000", "49999", "50000", "50001", "80000"})
    void 할인_후_금액이_50000원_이상이면_배송비가_없다(int subtotal) throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(subtotal)).andExpect(status().isCreated());

        int discount = memberDayDiscount(subtotal);
        expectPricing(result, subtotal, discount, baseShippingFee(subtotal - discount));
    }

    @ParameterizedTest(name = "지역 {0}")
    @CsvSource({"JEJU", "ISLAND"})
    void 제주와_도서는_무료배송이어도_3000원이_추가된다(String region) throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, region, itemWorth(60_000)).andExpect(status().isCreated());

        expectPricing(result, 60_000, memberDayDiscount(60_000), 3_000);
    }

    @Test
    void 제주는_배송비가_있어도_3000원이_추가된다() throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, "JEJU", itemWorth(10_000)).andExpect(status().isCreated());

        expectPricing(result, 10_000, memberDayDiscount(10_000), 6_000);
    }

    @ParameterizedTest(name = "지역 {0}")
    @CsvSource(value = {"SEOUL", "GYEONGGI", "null"}, nullValues = "null")
    void 다른_지역은_추가_배송비가_없다(String region) throws Exception {
        var result = place(BASIC_WITH_HISTORY, null, region, itemWorth(60_000)).andExpect(status().isCreated());

        expectPricing(result, 60_000, memberDayDiscount(60_000), 0);
    }

    // 결제 금액
    @Test
    void 결제_금액은_주문_금액에서_할인을_빼고_배송비를_더한_값이다() throws Exception {
        // VIP 60,000원, 도서 지역: 할인 6,000(+회원의 날), 배송비 0 + 3,000
        var result = place(VIP, null, "ISLAND", itemWorth(60_000)).andExpect(status().isCreated());

        int discount = 6_000 + memberDayDiscount(60_000);
        expectPricing(result, 60_000, discount, 3_000);
    }
}
