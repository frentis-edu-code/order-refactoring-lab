package com.example.shop.service;

import org.springframework.stereotype.Component;

/** 주문 접수 알림 */
@Component
public class OrderNotifier {

    private final NotificationSender sender;

    public OrderNotifier(NotificationSender sender) {
        this.sender = sender;
    }

    public void orderPlaced(String email, long orderId, int total) {
        try {
            sender.send(email, "주문이 접수되었습니다. 주문번호=" + orderId + ", 결제금액=" + total);
        } catch (Exception e) {
        }
    }
}
