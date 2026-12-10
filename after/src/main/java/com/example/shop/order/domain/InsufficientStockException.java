package com.example.shop.order.domain;

/** 재고 부족(409) */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
