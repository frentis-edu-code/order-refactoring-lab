package com.example.shop.config;

import com.example.shop.order.domain.DiscountPolicy;
import com.example.shop.order.domain.PricingPolicy;
import com.example.shop.order.domain.ShippingPolicy;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 스프링에 의존하지 않는 도메인 클래스를 빈으로 등록한다. */
@Configuration
public class PolicyConfig {

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    DiscountPolicy discountPolicy(Clock clock) {
        return new DiscountPolicy(clock);
    }

    @Bean
    ShippingPolicy shippingPolicy() {
        return new ShippingPolicy();
    }

    @Bean
    PricingPolicy pricingPolicy(DiscountPolicy discountPolicy, ShippingPolicy shippingPolicy) {
        return new PricingPolicy(discountPolicy, shippingPolicy);
    }
}
