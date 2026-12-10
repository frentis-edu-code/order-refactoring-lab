package com.example.shop.order.domain;

public record Product(long id, String name, int price, int stock) {

    public boolean hasStockFor(int quantity) {
        return stock >= quantity;
    }
}
