package com.example.shop.order.domain;

/** 요청이 업무 규칙에 맞지 않음(400) */
public class InvalidOrderException extends RuntimeException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
