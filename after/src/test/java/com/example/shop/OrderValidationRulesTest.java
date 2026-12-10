package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;

/** docs/rules.md의 재고, 입력 검사 규칙과 오류 응답 코드. */
@ExtendWith(OutputCaptureExtension.class)
class OrderValidationRulesTest extends ApiTestSupport {

    // 재고
    @Test
    void 재고보다_많이_주문하면_409이고_재고와_주문은_그대로다() throws Exception {
        long productId = product(10_000, 5);
        int before = orderCount();

        place(BASIC_WITH_HISTORY, null, "SEOUL", line(productId, 6)).andExpect(status().isConflict());

        assertEquals(5, stockOf(productId));
        assertEquals(before, orderCount());
    }

    @Test
    void 재고와_같은_수량은_주문되고_재고가_차감된다() throws Exception {
        long productId = product(10_000, 5);

        place(BASIC_WITH_HISTORY, null, "SEOUL", line(productId, 5)).andExpect(status().isCreated());

        assertEquals(0, stockOf(productId));
    }

    @Test
    void 여러_품목_중_하나라도_재고가_부족하면_다른_품목의_재고도_차감되지_않는다() throws Exception {
        long enough = product(10_000, 10);
        long scarce = product(10_000, 1);

        place(BASIC_WITH_HISTORY, null, "SEOUL", line(enough, 3), line(scarce, 2)).andExpect(status().isConflict());

        assertEquals(10, stockOf(enough));
        assertEquals(1, stockOf(scarce));
    }

    @Test
    void 같은_상품을_여러_줄로_나눠도_합친_수량이_재고보다_많으면_409이다() throws Exception {
        long productId = product(10_000, 30);
        int before = orderCount();

        place(BASIC_WITH_HISTORY, null, "SEOUL", line(productId, 20), line(productId, 20)).andExpect(status().isConflict());

        assertEquals(30, stockOf(productId));
        assertEquals(before, orderCount());
    }

    @Test
    void 같은_상품을_여러_줄로_나눠도_합친_수량이_재고_이하면_주문된다() throws Exception {
        long productId = product(10_000, 30);

        place(BASIC_WITH_HISTORY, null, "SEOUL", line(productId, 10), line(productId, 20)).andExpect(status().isCreated());

        assertEquals(0, stockOf(productId));
    }

    @Test
    void 견적은_재고를_차감하지_않고_주문도_저장하지_않는다() throws Exception {
        long productId = product(10_000, 5);
        int before = orderCount();

        estimate(BASIC_WITH_HISTORY, null, "SEOUL", line(productId, 2)).andExpect(status().isOk());

        assertEquals(5, stockOf(productId));
        assertEquals(before, orderCount());
    }

    // 입력 검사
    @Test
    void 품목이_없으면_400이다() throws Exception {
        place(BASIC_WITH_HISTORY, null, "SEOUL").andExpect(status().isBadRequest());
    }

    @Test
    void 품목_목록이_없으면_400이다() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\": 4, \"region\": \"SEOUL\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 수량이_0이면_400이다() throws Exception {
        place(BASIC_WITH_HISTORY, null, "SEOUL", line(1, 0)).andExpect(status().isBadRequest());
    }

    @Test
    void 수량이_음수이면_400이다() throws Exception {
        place(BASIC_WITH_HISTORY, null, "SEOUL", line(1, -1)).andExpect(status().isBadRequest());
    }

    @Test
    void 없는_회원은_404이다() throws Exception {
        place(9_999L, null, "SEOUL", line(1, 1)).andExpect(status().isNotFound());
    }

    @Test
    void 없는_상품은_404이다() throws Exception {
        place(BASIC_WITH_HISTORY, null, "SEOUL", line(9_999, 1)).andExpect(status().isNotFound());
    }

    // 알림 실패는 주문에 영향을 주지 않지만, 실패했다는 기록은 남는다 (5번 회원은 이메일이 없다)
    @Test
    void 알림을_보낼_수_없어도_주문은_접수된다() throws Exception {
        place(NEWCOMER, null, "SEOUL", itemWorth(20_000)).andExpect(status().isCreated());
    }

    @Test
    void 알림_발송이_실패하면_실패했다는_기록이_남는다(CapturedOutput output) throws Exception {
        place(NEWCOMER, null, "SEOUL", itemWorth(20_000)).andExpect(status().isCreated());

        assertTrue(output.getOut().contains("주문 알림을 보내지 못했습니다"));
    }

    @Test
    void 알림이_성공하면_실패_기록이_남지_않는다(CapturedOutput output) throws Exception {
        place(BASIC_WITH_HISTORY, null, "SEOUL", itemWorth(20_000)).andExpect(status().isCreated());

        assertFalse(output.getOut().contains("주문 알림을 보내지 못했습니다"));
    }
}
