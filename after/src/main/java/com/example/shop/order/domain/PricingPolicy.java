package com.example.shop.order.domain;

import java.util.List;

/** 주문 금액, 할인, 배송비를 합쳐 결제 금액의 재료를 계산한다. */
public class PricingPolicy {

    private final DiscountPolicy discountPolicy;
    private final ShippingPolicy shippingPolicy;

    public PricingPolicy(DiscountPolicy discountPolicy, ShippingPolicy shippingPolicy) {
        this.discountPolicy = discountPolicy;
        this.shippingPolicy = shippingPolicy;
    }

    public Pricing calculate(List<OrderLine> lines, Grade grade, String couponCode, boolean firstOrder, String region) {
        if (couponCode != null && !couponCode.isBlank() && !DiscountPolicy.isSupportedCoupon(couponCode)) {
            throw new InvalidOrderException("사용할 수 없는 쿠폰입니다: " + couponCode);
        }
        int subtotal = lines.stream().mapToInt(OrderLine::amount).sum();
        int discount = discountPolicy.calculate(subtotal, grade, couponCode, firstOrder);
        int shipping = shippingPolicy.fee(subtotal - discount, region);
        return new Pricing(subtotal, discount, shipping);
    }
}
