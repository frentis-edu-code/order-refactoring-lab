package com.example.shop.order.adapter.in.web;

import com.example.shop.order.application.OrderUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderUseCase orderUseCase;

    public OrderController(OrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@RequestBody OrderRequest request) {
        return OrderResponse.from(orderUseCase.placeOrder(request.toCommand()));
    }

    @PostMapping("/estimate")
    public OrderResponse estimate(@RequestBody OrderRequest request) {
        return OrderResponse.from(orderUseCase.estimate(request.toCommand()));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable long id) {
        return OrderResponse.from(orderUseCase.getOrder(id));
    }
}
