package com.example.shop.order.adapter.out.persistence;

import com.example.shop.order.application.port.CustomerPort;
import com.example.shop.order.domain.Customer;
import com.example.shop.order.domain.Grade;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcCustomerAdapter implements CustomerPort {

    private final JdbcTemplate jdbcTemplate;

    JdbcCustomerAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return jdbcTemplate.query(
                        "SELECT id, grade, email FROM customer WHERE id = ?",
                        (rs, rowNum) -> new Customer(rs.getLong("id"), Grade.from(rs.getString("grade")), rs.getString("email")),
                        id)
                .stream()
                .findFirst();
    }
}
