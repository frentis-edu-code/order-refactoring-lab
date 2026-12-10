package com.example.shop.dto;

import java.util.List;

public record OrderResponse(
        Long orderId,
        Long customerId,
        int subtotal,
        int discount,
        int shippingFee,
        int totalAmount,
        List<OrderItemResponse> items) {
}
