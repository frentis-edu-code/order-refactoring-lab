package com.example.shop.controller;

import com.example.shop.dto.OrderRequest;
import com.example.shop.dto.OrderResponse;
import com.example.shop.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@RequestBody OrderRequest request) {
        long start = System.currentTimeMillis();
        OrderResponse response = orderService.placeOrder(request);
        log.info("place 처리 시간: {}ms", System.currentTimeMillis() - start);
        return response;
    }

    @PostMapping("/estimate")
    public OrderResponse estimate(@RequestBody OrderRequest request) {
        long start = System.currentTimeMillis();
        OrderResponse response = orderService.estimate(request);
        log.info("estimate 처리 시간: {}ms", System.currentTimeMillis() - start);
        return response;
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable long id) {
        long start = System.currentTimeMillis();
        OrderResponse response = orderService.getOrder(id);
        log.info("get 처리 시간: {}ms", System.currentTimeMillis() - start);
        return response;
    }
}
