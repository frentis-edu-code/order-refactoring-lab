package com.example.shop.order.application.port;

import com.example.shop.order.domain.Customer;
import com.example.shop.order.domain.Order;

public interface NotificationPort {

    /** 보낼 수 없으면 예외를 던진다. 주문 접수를 막지는 않는다. */
    void orderPlaced(Customer customer, Order order);
}
