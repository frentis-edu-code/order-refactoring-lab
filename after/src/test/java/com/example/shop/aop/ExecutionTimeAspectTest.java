package com.example.shop.aop;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.shop.order.adapter.in.web.OrderController;
import com.example.shop.order.domain.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class ExecutionTimeAspectTest {

    @Autowired
    OrderController orderController;

    @Test
    void 주문_API는_처리_시간_Aspect가_적용된_프록시다() {
        assertTrue(AopUtils.isAopProxy(orderController));
    }

    @Test
    void 메서드가_예외로_끝나도_처리_시간이_기록된다(CapturedOutput output) {
        assertThrows(ResourceNotFoundException.class, () -> orderController.get(987_654));

        assertTrue(output.getOut().contains("get 처리 시간"));
    }
}
