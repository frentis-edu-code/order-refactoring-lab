package com.example.shop.order.application.port;

import com.example.shop.order.domain.Customer;
import java.util.Optional;

public interface CustomerPort {

    Optional<Customer> findById(Long id);
}
