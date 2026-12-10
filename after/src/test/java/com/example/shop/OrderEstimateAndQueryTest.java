package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 견적(estimate)은 주문(placeOrder)과 같은 금액을 계산하고, 저장한 주문은 그대로 조회된다. */
class OrderEstimateAndQueryTest extends ApiTestSupport {

    @ParameterizedTest(name = "회원 {0}, 쿠폰 {1}, 지역 {2}, 주문 금액 {3}원")
    @CsvSource(value = {
            "1, WELCOME, SEOUL, 30000",
            "2, WELCOME, JEJU, 45000",
            "3, null, ISLAND, 99999",
            "4, WELCOME, SEOUL, 100001",
            "5, WELCOME, SEOUL, 30000",
            "5, WELCOME, SEOUL, 29999",
            "1, null, SEOUL, 100000",
            "4, null, null, 12345",
    }, nullValues = "null")
    void 견적과_주문은_같은_금액을_계산한다(long customerId, String coupon, String region, int subtotal) throws Exception {
        long productId = product(subtotal, 10);

        // 견적을 먼저 낸다. 주문하면 쿠폰의 첫 주문 조건이 바뀌기 때문이다
        String estimated = estimate(customerId, coupon, region, line(productId, 1))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String placed = place(customerId, coupon, region, line(productId, 1))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        for (String field : new String[] {"subtotal", "discount", "shippingFee", "totalAmount"}) {
            assertEquals(
                    (Integer) JsonPath.read(placed, "$." + field),
                    (Integer) JsonPath.read(estimated, "$." + field),
                    field);
        }
    }

    @Test
    void 견적_응답에는_주문번호가_없다() throws Exception {
        estimate(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(20_000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").doesNotExist());
    }

    @Test
    void 견적도_요청_검사_규칙을_따른다() throws Exception {
        estimate(BASIC_WITH_HISTORY, null, "SEOUL").andExpect(status().isBadRequest());
        estimate(BASIC_WITH_HISTORY, null, "SEOUL", line(1, 0)).andExpect(status().isBadRequest());
        estimate(BASIC_WITH_HISTORY, "NO-SUCH-COUPON", "SEOUL", line(1, 1)).andExpect(status().isBadRequest());
        estimate(9_999L, null, "SEOUL", line(1, 1)).andExpect(status().isNotFound());
        estimate(BASIC_WITH_HISTORY, null, "SEOUL", line(9_999, 1)).andExpect(status().isNotFound());
    }

    @Test
    void 접수한_주문은_번호로_조회된다() throws Exception {
        long productId = product(12_000, 10);
        String placed = place(VIP, null, "SEOUL", line(productId, 2))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int orderId = JsonPath.read(placed, "$.orderId");

        int subtotal = 24_000;
        int discount = 2_400 + memberDayDiscount(subtotal);

        getOrder(orderId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.customerId").value(VIP))
                .andExpect(jsonPath("$.subtotal").value(subtotal))
                .andExpect(jsonPath("$.discount").value(discount))
                .andExpect(jsonPath("$.shippingFee").value(3_000))
                .andExpect(jsonPath("$.totalAmount").value(subtotal - discount + 3_000))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(productId))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(12_000));
    }

    @Test
    void 없는_주문_번호는_404이다() throws Exception {
        getOrder(987_654).andExpect(status().isNotFound());
    }
}
