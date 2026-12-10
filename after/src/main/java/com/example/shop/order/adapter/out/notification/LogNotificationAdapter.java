package com.example.shop.order.adapter.out.notification;

import com.example.shop.order.application.port.NotificationPort;
import com.example.shop.order.domain.Customer;
import com.example.shop.order.domain.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** 알림을 로그로 남기는 발송기. 메일이나 메신저로 바꾸면 이 클래스만 바뀐다. */
@Component
class LogNotificationAdapter implements NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationAdapter.class);

    @Override
    public void orderPlaced(Customer customer, Order order) {
        String email = customer.email();
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("수신 주소가 없습니다");
        }
        log.info("[알림] to={} message=주문이 접수되었습니다. 주문번호={}, 결제금액={}",
                email, order.id(), order.pricing().totalAmount());
    }
}
