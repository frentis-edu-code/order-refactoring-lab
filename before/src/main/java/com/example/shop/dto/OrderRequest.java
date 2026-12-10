package com.example.shop.dto;

import java.util.List;

public record OrderRequest(Long customerId, String couponCode, String region, List<OrderItemRequest> items) {
}
