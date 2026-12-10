package com.example.shop.order.domain;

import java.time.Clock;
import java.time.LocalDate;

/** 할인 규칙(등급 할인, 대량 구매 할인, 회원의 날, 쿠폰, 할인 상한). 시계만 주입받고 DB나 스프링에 의존하지 않는다. */
public class DiscountPolicy {

    public static final String WELCOME_COUPON = "WELCOME";

    private static final int BULK_PURCHASE_THRESHOLD = 100_000;
    private static final int BULK_PURCHASE_DISCOUNT = 5_000;
    private static final int MEMBER_DAY_OF_MONTH = 1;
    private static final int MEMBER_DAY_PERCENT = 1;
    private static final int WELCOME_MIN_AMOUNT = 30_000;
    private static final int WELCOME_DISCOUNT = 10_000;
    private static final int MAX_DISCOUNT_PERCENT = 30;

    private final Clock clock;

    public DiscountPolicy(Clock clock) {
        this.clock = clock;
    }

    public static boolean isSupportedCoupon(String couponCode) {
        return WELCOME_COUPON.equals(couponCode);
    }

    public int calculate(int subtotal, Grade grade, String couponCode, boolean firstOrder) {
        int total = gradeDiscount(subtotal, grade)
                + bulkPurchaseDiscount(subtotal)
                + memberDayDiscount(subtotal)
                + couponDiscount(subtotal, couponCode, firstOrder);
        return Math.min(total, subtotal * MAX_DISCOUNT_PERCENT / 100);
    }

    int gradeDiscount(int subtotal, Grade grade) {
        return subtotal * grade.discountPercent() / 100;
    }

    int bulkPurchaseDiscount(int subtotal) {
        return subtotal >= BULK_PURCHASE_THRESHOLD ? BULK_PURCHASE_DISCOUNT : 0;
    }

    int memberDayDiscount(int subtotal) {
        boolean memberDay = LocalDate.now(clock).getDayOfMonth() == MEMBER_DAY_OF_MONTH;
        return memberDay ? subtotal * MEMBER_DAY_PERCENT / 100 : 0;
    }

    int couponDiscount(int subtotal, String couponCode, boolean firstOrder) {
        boolean applicable = WELCOME_COUPON.equals(couponCode) && firstOrder && subtotal >= WELCOME_MIN_AMOUNT;
        return applicable ? WELCOME_DISCOUNT : 0;
    }
}
