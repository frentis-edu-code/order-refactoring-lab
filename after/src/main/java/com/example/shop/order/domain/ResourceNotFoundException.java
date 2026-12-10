package com.example.shop.order.domain;

/** 회원, 상품, 주문을 찾을 수 없음(404) */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
