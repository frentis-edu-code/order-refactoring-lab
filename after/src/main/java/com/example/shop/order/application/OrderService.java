package com.example.shop.order.application;

import com.example.shop.order.application.port.CustomerPort;
import com.example.shop.order.application.port.NotificationPort;
import com.example.shop.order.application.port.OrderPort;
import com.example.shop.order.application.port.ProductPort;
import com.example.shop.order.domain.Customer;
import com.example.shop.order.domain.DiscountPolicy;
import com.example.shop.order.domain.InsufficientStockException;
import com.example.shop.order.domain.InvalidOrderException;
import com.example.shop.order.domain.Order;
import com.example.shop.order.domain.OrderLine;
import com.example.shop.order.domain.Pricing;
import com.example.shop.order.domain.PricingPolicy;
import com.example.shop.order.domain.Product;
import com.example.shop.order.domain.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService implements OrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CustomerPort customers;
    private final ProductPort products;
    private final OrderPort orders;
    private final NotificationPort notifications;
    private final PricingPolicy pricingPolicy;

    public OrderService(
            CustomerPort customers,
            ProductPort products,
            OrderPort orders,
            NotificationPort notifications,
            PricingPolicy pricingPolicy) {
        this.customers = customers;
        this.products = products;
        this.orders = orders;
        this.notifications = notifications;
        this.pricingPolicy = pricingPolicy;
    }

    @Override
    @Transactional
    public Order placeOrder(OrderCommand command) {
        requireItems(command);
        Customer customer = findCustomer(command.customerId());
        Order draft = draft(command, customer, true);

        Order saved = orders.save(draft);
        saved.lines().forEach(line -> products.decreaseStock(line.productId(), line.quantity()));
        notifyCustomer(customer, saved);

        log.info("주문 접수 완료 orderId={} total={}", saved.id(), saved.pricing().totalAmount());
        return saved;
    }

    @Override
    public Order estimate(OrderCommand command) {
        requireItems(command);
        Customer customer = findCustomer(command.customerId());
        return draft(command, customer, false);
    }

    @Override
    public Order getOrder(long id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("주문을 찾을 수 없습니다: " + id));
    }

    private void requireItems(OrderCommand command) {
        if (command.items() == null || command.items().isEmpty()) {
            throw new InvalidOrderException("주문 품목이 없습니다");
        }
    }

    private Customer findCustomer(Long customerId) {
        return customers.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("회원을 찾을 수 없습니다: " + customerId));
    }

    private Order draft(OrderCommand command, Customer customer, boolean checkStock) {
        List<OrderLine> lines = toLines(command, checkStock);
        boolean firstOrder = DiscountPolicy.WELCOME_COUPON.equals(command.couponCode())
                && !orders.existsByCustomerId(customer.id());
        Pricing pricing = pricingPolicy.calculate(lines, customer.grade(), command.couponCode(), firstOrder, command.region());
        return new Order(null, customer.id(), command.region(), command.couponCode(), pricing, lines);
    }

    /** 품목을 검사하고 현재 단가를 붙인다. 재고 확인은 주문할 때만 하고, 같은 상품은 줄이 나뉘어 있어도 수량을 합쳐서 확인한다. */
    private List<OrderLine> toLines(OrderCommand command, boolean checkStock) {
        List<OrderLine> lines = new ArrayList<>();
        Map<Long, Integer> requested = new HashMap<>();
        for (OrderCommand.Item item : command.items()) {
            if (item.quantity() < 1) {
                throw new InvalidOrderException("수량은 1 이상이어야 합니다: productId=" + item.productId());
            }
            Product product = products.findById(item.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("상품을 찾을 수 없습니다: " + item.productId()));
            int totalQuantity = requested.merge(item.productId(), item.quantity(), Integer::sum);
            if (checkStock && !product.hasStockFor(totalQuantity)) {
                throw new InsufficientStockException("재고가 부족합니다: " + product.name());
            }
            lines.add(new OrderLine(product.id(), item.quantity(), product.price()));
        }
        return lines;
    }

    private void notifyCustomer(Customer customer, Order order) {
        try {
            notifications.orderPlaced(customer, order);
        } catch (RuntimeException e) {
            log.warn("주문 알림을 보내지 못했습니다 orderId={}: {}", order.id(), e.getMessage());
        }
    }
}
