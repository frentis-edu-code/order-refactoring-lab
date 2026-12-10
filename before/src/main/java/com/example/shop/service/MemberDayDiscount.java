package com.example.shop.service;

import java.time.LocalDate;
import org.springframework.stereotype.Component;

/** 회원의 날 할인. 매월 1일 주문은 주문 금액의 1%를 할인한다. */
@Component
public class MemberDayDiscount {

    private static final int MEMBER_DAY = 1;
    private static final int PERCENT = 1;

    public int of(int subtotal) {
        if (LocalDate.now().getDayOfMonth() == MEMBER_DAY) {
            return subtotal * PERCENT / 100;
        }
        return 0;
    }
}
