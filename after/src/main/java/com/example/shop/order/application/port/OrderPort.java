package com.example.shop.order.application.port;

import com.example.shop.order.domain.Order;
import java.util.Optional;

public interface OrderPort {

    /** 주문과 품목을 저장하고 번호가 붙은 주문을 돌려준다. */
    Order save(Order order);

    Optional<Order> findById(long id);

    boolean existsByCustomerId(long customerId);
}
