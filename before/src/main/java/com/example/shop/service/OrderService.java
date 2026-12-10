package com.example.shop.service;

import com.example.shop.dto.OrderItemRequest;
import com.example.shop.dto.OrderItemResponse;
import com.example.shop.dto.OrderRequest;
import com.example.shop.dto.OrderResponse;
import com.example.shop.exception.BadRequestException;
import com.example.shop.exception.NotFoundException;
import com.example.shop.exception.OutOfStockException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 주문 접수, 견적, 주문 조회 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final JdbcTemplate jdbcTemplate;
    private final OrderPricing pricing;
    private final OrderNotifier notifier;

    public OrderService(JdbcTemplate jdbcTemplate, OrderPricing pricing, OrderNotifier notifier) {
        this.jdbcTemplate = jdbcTemplate;
        this.pricing = pricing;
        this.notifier = notifier;
    }

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        requireItems(request);
        Map<String, Object> customer = findCustomer(request.customerId());
        List<OrderItemResponse> lines = findLines(request.items(), true);
        Price price = pricing.forOrder(subtotal(lines), (String) customer.get("grade"),
                request.couponCode(), isFirstOrder(request.customerId()), request.region());

        long orderId = insertOrder(request, price);
        for (OrderItemResponse line : lines) {
            jdbcTemplate.update(
                    "INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                    orderId, line.productId(), line.quantity(), line.unitPrice());
            jdbcTemplate.update(
                    "UPDATE product SET stock = stock - ? WHERE id = ?", line.quantity(), line.productId());
        }
        notifier.orderPlaced((String) customer.get("email"), orderId, price.total());

        log.info("주문 접수 완료 orderId={} total={}", orderId, price.total());
        return new OrderResponse(orderId, request.customerId(),
                price.subtotal(), price.discount(), price.shipping(), price.total(), lines);
    }

    public OrderResponse estimate(OrderRequest request) {
        requireItems(request);
        Map<String, Object> customer = findCustomer(request.customerId());
        List<OrderItemResponse> lines = findLines(request.items(), false);
        Price price = pricing.forEstimate(subtotal(lines), (String) customer.get("grade"),
                request.couponCode(), isFirstOrder(request.customerId()), request.region());

        return new OrderResponse(null, request.customerId(),
                price.subtotal(), price.discount(), price.shipping(), price.total(), lines);
    }

    public OrderResponse getOrder(long id) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, customer_id, subtotal, discount, shipping_fee, total_amount FROM orders WHERE id = ?", id);
        if (rows.isEmpty()) {
            throw new NotFoundException("주문을 찾을 수 없습니다: " + id);
        }
        Map<String, Object> row = rows.get(0);

        List<OrderItemResponse> lines = new ArrayList<>();
        List<Map<String, Object>> itemRows = jdbcTemplate.queryForList(
                "SELECT product_id, quantity, unit_price FROM order_item WHERE order_id = ? ORDER BY id", id);
        for (Map<String, Object> itemRow : itemRows) {
            lines.add(new OrderItemResponse(
                    ((Number) itemRow.get("product_id")).longValue(),
                    ((Number) itemRow.get("quantity")).intValue(),
                    ((Number) itemRow.get("unit_price")).intValue()));
        }

        return new OrderResponse(
                ((Number) row.get("id")).longValue(),
                ((Number) row.get("customer_id")).longValue(),
                ((Number) row.get("subtotal")).intValue(),
                ((Number) row.get("discount")).intValue(),
                ((Number) row.get("shipping_fee")).intValue(),
                ((Number) row.get("total_amount")).intValue(),
                lines);
    }

    private void requireItems(OrderRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new BadRequestException("주문 품목이 없습니다");
        }
    }

    private Map<String, Object> findCustomer(Long customerId) {
        List<Map<String, Object>> customers = jdbcTemplate.queryForList(
                "SELECT id, name, grade, email FROM customer WHERE id = ?", customerId);
        if (customers.isEmpty()) {
            throw new NotFoundException("회원을 찾을 수 없습니다: " + customerId);
        }
        return customers.get(0);
    }

    /** 품목마다 상품을 조회해 단가를 붙인다. 주문 접수일 때는 같은 상품의 수량을 합쳐 재고와 비교한다. */
    private List<OrderItemResponse> findLines(List<OrderItemRequest> items, boolean checkStock) {
        List<OrderItemResponse> lines = new ArrayList<>();
        Map<Long, Integer> requested = new HashMap<>();
        for (OrderItemRequest item : items) {
            if (item.quantity() < 1) {
                throw new BadRequestException("수량은 1 이상이어야 합니다: productId=" + item.productId());
            }
            List<Map<String, Object>> found = jdbcTemplate.queryForList(
                    "SELECT id, name, price, stock FROM product WHERE id = ?", item.productId());
            if (found.isEmpty()) {
                throw new NotFoundException("상품을 찾을 수 없습니다: " + item.productId());
            }
            Map<String, Object> product = found.get(0);
            int quantity = requested.merge(item.productId(), item.quantity(), Integer::sum);
            if (checkStock && ((Number) product.get("stock")).intValue() < quantity) {
                throw new OutOfStockException("재고가 부족합니다: " + product.get("name"));
            }
            lines.add(new OrderItemResponse(item.productId(), item.quantity(), ((Number) product.get("price")).intValue()));
        }
        return lines;
    }

    private boolean isFirstOrder(Long customerId) {
        Integer orderCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE customer_id = ?", Integer.class, customerId);
        return orderCount != null && orderCount == 0;
    }

    private long insertOrder(OrderRequest request, Price price) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, region, coupon_code, subtotal, discount, shipping_fee, total_amount, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, request.customerId());
            ps.setString(2, request.region());
            ps.setString(3, request.couponCode());
            ps.setInt(4, price.subtotal());
            ps.setInt(5, price.discount());
            ps.setInt(6, price.shipping());
            ps.setInt(7, price.total());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    private int subtotal(List<OrderItemResponse> lines) {
        int subtotal = 0;
        for (OrderItemResponse line : lines) {
            subtotal += line.unitPrice() * line.quantity();
        }
        return subtotal;
    }
}
