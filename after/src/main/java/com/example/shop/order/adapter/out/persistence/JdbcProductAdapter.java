package com.example.shop.order.adapter.out.persistence;

import com.example.shop.order.application.port.ProductPort;
import com.example.shop.order.domain.Product;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcProductAdapter implements ProductPort {

    private final JdbcTemplate jdbcTemplate;

    JdbcProductAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jdbcTemplate.query(
                        "SELECT id, name, price, stock FROM product WHERE id = ?",
                        (rs, rowNum) -> new Product(rs.getLong("id"), rs.getString("name"), rs.getInt("price"), rs.getInt("stock")),
                        id)
                .stream()
                .findFirst();
    }

    @Override
    public void decreaseStock(long productId, int quantity) {
        jdbcTemplate.update("UPDATE product SET stock = stock - ? WHERE id = ?", quantity, productId);
    }
}
