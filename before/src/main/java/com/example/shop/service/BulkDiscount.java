package com.example.shop.service;

import org.springframework.stereotype.Component;

/** 대량 구매 할인 */
@Component
public class BulkDiscount {

    private static final int THRESHOLD = 100_000;
    private static final int AMOUNT = 5_000;

    public int of(int subtotal) {
        if (subtotal > THRESHOLD) {
            return AMOUNT;
        }
        return 0;
    }
}
