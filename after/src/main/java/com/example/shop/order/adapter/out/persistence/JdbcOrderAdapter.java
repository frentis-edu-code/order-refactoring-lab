package com.example.shop.order.adapter.out.persistence;

import com.example.shop.order.application.port.OrderPort;
import com.example.shop.order.domain.Order;
import com.example.shop.order.domain.OrderLine;
import com.example.shop.order.domain.Pricing;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
class JdbcOrderAdapter implements OrderPort {

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    JdbcOrderAdapter(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    @Override
    public Order save(Order order) {
        Pricing pricing = order.pricing();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, region, coupon_code, subtotal, discount, shipping_fee, total_amount, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.customerId());
            ps.setString(2, order.region());
            ps.setString(3, order.couponCode());
            ps.setInt(4, pricing.subtotal());
            ps.setInt(5, pricing.discount());
            ps.setInt(6, pricing.shippingFee());
            ps.setInt(7, pricing.totalAmount());
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now(clock)));
            return ps;
        }, keyHolder);
        long orderId = keyHolder.getKey().longValue();

        for (OrderLine line : order.lines()) {
            jdbcTemplate.update(
                    "INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                    orderId, line.productId(), line.quantity(), line.unitPrice());
        }
        return order.withId(orderId);
    }

    @Override
    public Optional<Order> findById(long id) {
        return jdbcTemplate.query(
                        "SELECT id, customer_id, region, coupon_code, subtotal, discount, shipping_fee FROM orders WHERE id = ?",
                        (rs, rowNum) -> new Order(
                                rs.getLong("id"),
                                rs.getLong("customer_id"),
                                rs.getString("region"),
                                rs.getString("coupon_code"),
                                new Pricing(rs.getInt("subtotal"), rs.getInt("discount"), rs.getInt("shipping_fee")),
                                findLines(id)),
                        id)
                .stream()
                .findFirst();
    }

    @Override
    public boolean existsByCustomerId(long customerId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE customer_id = ?", Integer.class, customerId);
        return count != null && count > 0;
    }

    private List<OrderLine> findLines(long orderId) {
        return jdbcTemplate.query(
                "SELECT product_id, quantity, unit_price FROM order_item WHERE order_id = ? ORDER BY id",
                (rs, rowNum) -> new OrderLine(rs.getLong("product_id"), rs.getInt("quantity"), rs.getInt("unit_price")),
                orderId);
    }
}
