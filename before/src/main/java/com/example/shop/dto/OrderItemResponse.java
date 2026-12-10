package com.example.shop.dto;

public record OrderItemResponse(Long productId, int quantity, int unitPrice) {
}
