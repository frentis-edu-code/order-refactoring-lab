package com.example.shop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** 알림 발송. 실습에서는 실제로 보내지 않고 로그로 남긴다. 수신 주소가 없으면 예외를 던진다. */
@Component
public class NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(NotificationSender.class);

    public void send(String email, String message) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("수신 주소가 없습니다");
        }
        log.info("[알림] to={} message={}", email, message);
    }
}
