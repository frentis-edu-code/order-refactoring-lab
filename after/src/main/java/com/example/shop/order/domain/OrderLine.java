package com.example.shop.order.domain;

/** 주문 품목 한 줄. 단가는 주문 시점의 값이다. */
public record OrderLine(long productId, int quantity, int unitPrice) {

    /** 주문 금액 규칙: 단가 × 수량 */
    public int amount() {
        return unitPrice * quantity;
    }
}
