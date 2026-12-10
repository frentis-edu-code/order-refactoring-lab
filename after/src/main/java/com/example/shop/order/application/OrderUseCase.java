package com.example.shop.order.application;

import com.example.shop.order.domain.Order;

public interface OrderUseCase {

    Order placeOrder(OrderCommand command);

    Order estimate(OrderCommand command);

    Order getOrder(long id);
}
