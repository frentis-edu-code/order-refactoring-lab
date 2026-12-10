package com.example.shop.order.adapter.in.web;

import com.example.shop.order.domain.Order;
import java.util.List;

public record OrderResponse(
        Long orderId,
        Long customerId,
        int subtotal,
        int discount,
        int shippingFee,
        int totalAmount,
        List<OrderItemResponse> items) {

    static OrderResponse from(Order order) {
        return new OrderResponse(
                order.id(),
                order.customerId(),
                order.pricing().subtotal(),
                order.pricing().discount(),
                order.pricing().shippingFee(),
                order.pricing().totalAmount(),
                order.lines().stream()
                        .map(line -> new OrderItemResponse(line.productId(), line.quantity(), line.unitPrice()))
                        .toList());
    }
}
