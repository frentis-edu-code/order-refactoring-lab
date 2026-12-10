package com.example.shop.order.application.port;

import com.example.shop.order.domain.Product;
import java.util.Optional;

public interface ProductPort {

    Optional<Product> findById(Long id);

    void decreaseStock(long productId, int quantity);
}
