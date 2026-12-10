package com.example.shop.service;

/** 주문 금액, 할인 합계, 배송비, 결제 금액 */
public record Price(int subtotal, int discount, int shipping, int total) {
}
