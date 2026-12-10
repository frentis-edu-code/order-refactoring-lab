package com.example.shop.order.application;

import java.util.List;

/** 주문 접수와 견적에 쓰는 입력. */
public record OrderCommand(Long customerId, String couponCode, String region, List<Item> items) {

    public record Item(Long productId, int quantity) {
    }
}
