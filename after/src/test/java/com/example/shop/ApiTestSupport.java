package com.example.shop;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * HTTP API로만 동작을 확인하는 테스트의 공통 도구.
 * 내부 구조를 건드리지 않으므로 리팩토링 중에도 같은 테스트로 동작 유지를 확인할 수 있다.
 * 각 테스트는 트랜잭션 안에서 실행되고 끝나면 롤백된다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class ApiTestSupport {

    // data.sql의 회원
    static final long VIP = 1;
    static final long GOLD = 2;
    static final long SILVER = 3;
    static final long BASIC_WITH_HISTORY = 4;
    static final long NEWCOMER = 5;

    private static final AtomicLong NEXT_PRODUCT_ID = new AtomicLong(1000);

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    record Line(long productId, int quantity) {
    }

    static Line line(long productId, int quantity) {
        return new Line(productId, quantity);
    }

    /** 테스트 전용 상품을 넣고 id를 돌려준다. */
    long product(int price, int stock) {
        long id = NEXT_PRODUCT_ID.incrementAndGet();
        jdbcTemplate.update("INSERT INTO product (id, name, price, stock) VALUES (?, ?, ?, ?)",
                id, "테스트 상품 " + id, price, stock);
        return id;
    }

    /** 금액이 subtotal인 품목 한 줄을 만든다(단가 = subtotal, 수량 1). */
    Line itemWorth(int subtotal) {
        return line(product(subtotal, 10), 1);
    }

    int stockOf(long productId) {
        return jdbcTemplate.queryForObject("SELECT stock FROM product WHERE id = ?", Integer.class, productId);
    }

    int orderCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
    }

    ResultActions place(Long customerId, String coupon, String region, Line... lines) throws Exception {
        return mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content(json(customerId, coupon, region, lines)));
    }

    ResultActions estimate(Long customerId, String coupon, String region, Line... lines) throws Exception {
        return mockMvc.perform(post("/api/orders/estimate").contentType(MediaType.APPLICATION_JSON)
                .content(json(customerId, coupon, region, lines)));
    }

    ResultActions getOrder(long orderId) throws Exception {
        return mockMvc.perform(get("/api/orders/{id}", orderId));
    }

    static String json(Long customerId, String coupon, String region, Line... lines) {
        String items = Stream.of(lines)
                .map(l -> "{\"productId\": %d, \"quantity\": %d}".formatted(l.productId(), l.quantity()))
                .collect(Collectors.joining(", "));
        return "{\"customerId\": %s, \"couponCode\": %s, \"region\": %s, \"items\": [%s]}".formatted(
                customerId, quoted(coupon), quoted(region), items);
    }

    private static String quoted(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    /**
     * 회원의 날 기대값. 오늘이 1일이면 주문 금액의 1%(원 미만 버림), 아니면 0.
     * 시스템 날짜를 고정할 방법이 없어서, 기대값 쪽에서 오늘 날짜를 보고 맞춘다.
     */
    static int memberDayDiscount(int subtotal) {
        return LocalDate.now().getDayOfMonth() == 1 ? subtotal / 100 : 0;
    }

    /** 배송비 기대값에서 할인 후 금액으로 기본 배송비(지역 가산 제외)를 구한다. */
    static int baseShippingFee(int amountAfterDiscount) {
        return amountAfterDiscount >= 50_000 ? 0 : 3_000;
    }

    /** 지역 가산이 없는 주문의 배송비를 배송비 규칙으로 구해 확인한다. */
    static ResultActions expectPricing(ResultActions result, int subtotal, int discount) throws Exception {
        return expectPricing(result, subtotal, discount, baseShippingFee(subtotal - discount));
    }

    /** 응답이 주문 금액, 할인 합계, 배송비를 담고 있고 결제 금액이 결제 금액 규칙대로인지 확인한다. */
    static ResultActions expectPricing(ResultActions result, int subtotal, int discount, int shipping) throws Exception {
        return result
                .andExpect(jsonPath("$.subtotal").value(subtotal))
                .andExpect(jsonPath("$.discount").value(discount))
                .andExpect(jsonPath("$.shippingFee").value(shipping))
                .andExpect(jsonPath("$.totalAmount").value(subtotal - discount + shipping));
    }
}
