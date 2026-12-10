package com.example.shop.order.domain;

/** 배송비 규칙. */
public class ShippingPolicy {

    private static final int FREE_SHIPPING_MIN_AMOUNT = 50_000;
    private static final int BASE_FEE = 3_000;
    private static final int REMOTE_AREA_SURCHARGE = 3_000;

    public int fee(int amountAfterDiscount, String region) {
        int fee = amountAfterDiscount >= FREE_SHIPPING_MIN_AMOUNT ? 0 : BASE_FEE;
        if (isRemoteArea(region)) {
            fee += REMOTE_AREA_SURCHARGE;
        }
        return fee;
    }

    private boolean isRemoteArea(String region) {
        return "JEJU".equals(region) || "ISLAND".equals(region);
    }
}
