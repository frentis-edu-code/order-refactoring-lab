package com.example.shop.order.domain;

import java.util.List;

/** 주문. 아직 저장하지 않은 주문(견적 포함)은 id가 null이다. */
public record Order(
        Long id,
        long customerId,
        String region,
        String couponCode,
        Pricing pricing,
        List<OrderLine> lines) {

    public Order withId(long newId) {
        return new Order(newId, customerId, region, couponCode, pricing, lines);
    }
}
