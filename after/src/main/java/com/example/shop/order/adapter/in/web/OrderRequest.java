package com.example.shop.order.adapter.in.web;

import com.example.shop.order.application.OrderCommand;
import java.util.List;

public record OrderRequest(Long customerId, String couponCode, String region, List<OrderItemRequest> items) {

    OrderCommand toCommand() {
        List<OrderCommand.Item> commandItems = items == null
                ? null
                : items.stream().map(item -> new OrderCommand.Item(item.productId(), item.quantity())).toList();
        return new OrderCommand(customerId, couponCode, region, commandItems);
    }
}
