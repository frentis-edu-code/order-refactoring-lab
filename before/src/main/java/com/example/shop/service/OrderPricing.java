package com.example.shop.service;

import com.example.shop.exception.BadRequestException;
import org.springframework.stereotype.Component;

/** 주문 금액에 할인과 배송비를 더해 결제 금액을 계산한다. 주문 접수용과 견적용이 있다. */
@Component
public class OrderPricing {

    private static final int VIP_PERCENT = 10;
    private static final int GOLD_PERCENT = 5;
    private static final int SILVER_PERCENT = 2;
    private static final String WELCOME_COUPON = "WELCOME";
    private static final int WELCOME_MIN_SUBTOTAL = 30_000;
    private static final int WELCOME_AMOUNT = 10_000;
    private static final int MAX_DISCOUNT_PERCENT = 30;
    private static final int FREE_SHIPPING_FROM = 50_000;
    private static final int SHIPPING_FEE = 3_000;
    private static final int REMOTE_AREA_FEE = 3_000;

    private final BulkDiscount bulkDiscount;
    private final MemberDayDiscount memberDayDiscount;

    public OrderPricing(BulkDiscount bulkDiscount, MemberDayDiscount memberDayDiscount) {
        this.bulkDiscount = bulkDiscount;
        this.memberDayDiscount = memberDayDiscount;
    }

    /** 주문 접수 금액 */
    public Price forOrder(int subtotal, String grade, String couponCode, boolean firstOrder, String region) {
        int gradeDiscount = 0;
        if ("VIP".equals(grade)) {
            gradeDiscount = subtotal * VIP_PERCENT / 100;
        } else if ("GOLD".equals(grade)) {
            gradeDiscount = subtotal * GOLD_PERCENT / 100;
        } else if ("SILVER".equals(grade)) {
            gradeDiscount = subtotal * SILVER_PERCENT / 100;
        }

        int couponDiscount = 0;
        if (couponCode != null && !couponCode.isBlank()) {
            if (!WELCOME_COUPON.equals(couponCode)) {
                throw new BadRequestException("사용할 수 없는 쿠폰입니다: " + couponCode);
            }
            if (firstOrder && subtotal >= WELCOME_MIN_SUBTOTAL) {
                couponDiscount = WELCOME_AMOUNT;
            }
        }

        int discount = gradeDiscount + bulkDiscount.of(subtotal) + memberDayDiscount.of(subtotal) + couponDiscount;
        int maxDiscount = subtotal * MAX_DISCOUNT_PERCENT / 100;
        if (discount > maxDiscount) {
            discount = maxDiscount;
        }

        int shipping = 0;
        if (subtotal - discount < FREE_SHIPPING_FROM) {
            shipping = SHIPPING_FEE;
        }
        if ("JEJU".equals(region) || "ISLAND".equals(region)) {
            shipping += REMOTE_AREA_FEE;
        }

        return new Price(subtotal, discount, shipping, subtotal - discount + shipping);
    }

    /** 견적 금액 */
    public Price forEstimate(int subtotal, String grade, String couponCode, boolean firstOrder, String region) {
        int gradeDiscount = 0;
        if ("VIP".equals(grade)) {
            gradeDiscount = subtotal * VIP_PERCENT / 100;
        } else if ("GOLD".equals(grade)) {
            gradeDiscount = subtotal * GOLD_PERCENT / 100;
        } else if ("SILVER".equals(grade)) {
            gradeDiscount = subtotal * SILVER_PERCENT / 100;
        }

        int couponDiscount = 0;
        if (couponCode != null && !couponCode.isBlank()) {
            if (!WELCOME_COUPON.equals(couponCode)) {
                throw new BadRequestException("사용할 수 없는 쿠폰입니다: " + couponCode);
            }
            if (firstOrder && subtotal >= WELCOME_MIN_SUBTOTAL) {
                couponDiscount = WELCOME_AMOUNT;
            }
        }

        int discount = gradeDiscount + bulkDiscount.of(subtotal) + memberDayDiscount.of(subtotal) + couponDiscount;
        int maxDiscount = subtotal * MAX_DISCOUNT_PERCENT / 100;
        if (discount > maxDiscount) {
            discount = maxDiscount;
        }

        int shipping = 0;
        if (subtotal - discount < FREE_SHIPPING_FROM) {
            shipping = SHIPPING_FEE;
        }
        if ("JEJU".equals(region) || "ISLAND".equals(region)) {
            shipping += REMOTE_AREA_FEE;
        }

        return new Price(subtotal, discount, shipping, subtotal - discount + shipping);
    }
}
