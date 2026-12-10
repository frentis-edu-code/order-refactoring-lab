package com.example.shop.order.domain;

/** 주문 한 건의 금액 계산 결과. 결제 금액은 주문 금액 − 할인 합계 + 배송비로 구한다. */
public record Pricing(int subtotal, int discount, int shippingFee) {

    public int totalAmount() {
        return subtotal - discount + shippingFee;
    }
}
