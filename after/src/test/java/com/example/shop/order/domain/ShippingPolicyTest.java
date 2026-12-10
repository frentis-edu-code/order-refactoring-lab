package com.example.shop.order.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ShippingPolicyTest {

    private final ShippingPolicy policy = new ShippingPolicy();

    @Test
    void 할인_후_금액이_50000원_이상이면_무료다() {
        assertEquals(3_000, policy.fee(49_999, "SEOUL"));
        assertEquals(0, policy.fee(50_000, "SEOUL"));
    }

    @Test
    void 제주와_도서는_3000원이_추가된다() {
        assertEquals(3_000, policy.fee(60_000, "JEJU"));
        assertEquals(3_000, policy.fee(60_000, "ISLAND"));
        assertEquals(6_000, policy.fee(10_000, "JEJU"));
        assertEquals(0, policy.fee(60_000, null));
    }
}
